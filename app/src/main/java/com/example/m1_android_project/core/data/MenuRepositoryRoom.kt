package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.database.dao.MenuDao
import com.example.m1_android_project.core.database.entity.MenuEntity
import com.example.m1_android_project.core.database.mapper.toDomain
import com.example.m1_android_project.core.database.mapper.toEntity
import com.example.m1_android_project.core.model.ElementMenu
import com.example.m1_android_project.core.model.Menu
import com.example.m1_android_project.core.model.PlaceMenu
import java.time.Clock
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Singleton
class MenuRepositoryRoom @Inject constructor(
    private val dao: MenuDao,
    private val horloge: Clock,
) : MenuRepository {

    // Deux ouvertures en même temps ne créent qu'un brouillon
    private val verrou = Mutex()

    override fun observer(id: Long): Flow<Menu?> = dao.observer(id).map { it?.toDomain() }

    override fun observerParIds(ids: List<Long>): Flow<List<Menu>> = dao.observerParIds(ids).map { menus ->
        val parId = menus.associateBy { it.menu.id }
        ids.mapNotNull { parId[it]?.toDomain() }
    }

    override suspend fun brouillon(): Long = verrou.withLock {
        dao.brouillon() ?: dao.creer(MenuEntity(occasion = null, convives = Menu.CONVIVES_PAR_DEFAUT, creeLe = horloge.millis(), garde = false))
    }

    override suspend fun changer(id: Long, occasion: String?, convives: Int) =
        dao.changer(id, nettoyerOccasion(occasion), convives.coerceIn(Menu.CONVIVES))

    override suspend fun placer(id: Long, place: PlaceMenu, element: ElementMenu?) {
        if (element == null) dao.liberer(id, place) else dao.placer(element.toEntity(id, place))
    }

    override suspend fun garder(id: Long) = dao.garder(id)
}
