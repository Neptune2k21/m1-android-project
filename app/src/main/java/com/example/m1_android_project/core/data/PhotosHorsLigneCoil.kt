package com.example.m1_android_project.core.data

import android.content.Context
import coil3.SingletonImageLoader
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Singleton
import com.example.m1_android_project.core.di.IoDispatcher

/** Coil garde les aperçus ; une copie interne dédiée protège les photos favorites de son éviction. */
@Singleton
class PhotosHorsLigneCoil @Inject constructor(
    @ApplicationContext private val contexte: Context,
    private val client: OkHttpClient,
    @IoDispatcher private val io: CoroutineDispatcher,
) : PhotosHorsLigne {

    override fun garder(urls: List<String>) {
        val chargeur = SingletonImageLoader.get(contexte)
        for (url in urls) {
            if (chargeur.diskCache?.openSnapshot(url)?.use { true } == true) continue
            chargeur.enqueue(ImageRequest.Builder(contexte).data(url).memoryCachePolicy(CachePolicy.DISABLED).build())
        }
    }

    override suspend fun garderFavori(id: String, url: String?): Boolean {
        if (url.isNullOrBlank() || !url.startsWith("http")) return true
        return withContext(io) {
            val destination = fichierFavori(id)
            if (destination.isFile) return@withContext true

            val temporaire = File(destination.parentFile, "${destination.name}.tmp")
            temporaire.delete()
            destination.parentFile?.mkdirs()
            try {
                val instantane = SingletonImageLoader.get(contexte).diskCache?.openSnapshot(url)
                val copieDepuisCache = instantane?.use { snapshot ->
                    File(snapshot.data.toString()).inputStream().use { entree ->
                        FileOutputStream(temporaire).use { sortie ->
                            entree.copyTo(sortie)
                            sortie.fd.sync()
                        }
                    }
                    temporaire.isFile
                } == true
                if (copieDepuisCache && temporaire.renameTo(destination)) return@withContext true
                temporaire.delete()

                val requete = Request.Builder().url(url).build()
                client.newCall(requete).execute().use { reponse ->
                    val corps = reponse.body
                    if (!reponse.isSuccessful || corps.contentType()?.type != "image") {
                        temporaire.delete()
                        return@withContext false
                    }
                    destination.parentFile?.mkdirs()
                    FileOutputStream(temporaire).use { sortie ->
                        corps.byteStream().use { entree -> entree.copyTo(sortie) }
                        sortie.fd.sync()
                    }
                }
                if (!temporaire.renameTo(destination)) {
                    temporaire.delete()
                    destination.isFile
                } else {
                    true
                }
            } catch (annulation: CancellationException) {
                temporaire.delete()
                throw annulation
            } catch (_: Exception) {
                temporaire.delete()
                false
            }
        }
    }

    override fun photoFavori(id: String): String? =
        fichierFavori(id).takeIf(File::isFile)?.toURI()?.toString()

    override fun oublierFavori(id: String) {
        fichierFavori(id).delete()
    }

    private fun fichierFavori(id: String): File {
        val nom = MessageDigest.getInstance("SHA-256")
            .digest(id.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        return File(File(contexte.filesDir, DOSSIER_FAVORIS), "$nom.image")
    }

    private companion object {
        const val DOSSIER_FAVORIS = "photos-favoris"
    }
}
