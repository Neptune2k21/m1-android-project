package com.example.m1_android_project.core.data

interface RegionsRepository {
    suspend fun pays(): List<PaysCarte>
}
