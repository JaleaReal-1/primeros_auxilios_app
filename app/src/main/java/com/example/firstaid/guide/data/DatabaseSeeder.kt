package com.example.firstaid.guide.data

object DatabaseSeeder {

    /**
     * Inserta datos iniciales si la base de datos está vacía.
     * Llamar desde un contexto/coroutine seguro (Dispatchers.IO o lifecycleScope).
     */
    suspend fun seed(db: FirstAidDatabase) {
        val categoryDao = db.categoryDao()
        val contentDao = db.contentDao()

        // Si ya hay categorías, no seedear
        val existing = categoryDao.getAll()
        if (existing.isNotEmpty()) return

        // Insertar categorías y recuperar sus ids (Long -> Int)
        val id1 = categoryDao.insert(
            CategoryEntity(name = "Primeros auxilios básicos",
                description = "Cortes, quemaduras, fracturas, RCP básico.")
        ).toInt()

        val id2 = categoryDao.insert(
            CategoryEntity(name = "Seguridad y preparación",
                description = "Medidas preventivas, botiquín, planes.")
        ).toInt()

        val id3 = categoryDao.insert(
            CategoryEntity(name = "Primeros auxilios psicológicos",
                description = "Apoyo emocional en crisis y acompañamiento.")
        ).toInt()

        val id4 = categoryDao.insert(
            CategoryEntity(name = "Enfermedades epidémicas",
                description = "Cuidados y aislamiento en brotes.")
        ).toInt()

        // Insertar contenidos de ejemplo
        contentDao.insert(ContentEntity(categoryId = id1,
            title = "Corte leve",
            steps = "1. Lavar con agua y jabón.\n2. Aplicar presión si sangra.\n3. Cubrir con gasa estéril."
        ))

        contentDao.insert(ContentEntity(categoryId = id1,
            title = "Quemadura leve",
            steps = "1. Enfriar con agua corriente 10 minutos.\n2. No aplicar cremas ni aceites.\n3. Cubrir ligeramente."
        ))

        contentDao.insert(ContentEntity(categoryId = id2,
            title = "Preparar botiquín",
            steps = "Gasas, vendajes, alcohol, termómetro, guantes, tijeras pequeñas."
        ))

        contentDao.insert(ContentEntity(categoryId = id3,
            title = "Crisis de pánico",
            steps = "1. Mantener la calma.\n2. Respiraciones lentas guiadas.\n3. Buscar ayuda profesional si persiste."
        ))

        contentDao.insert(ContentEntity(categoryId = id4,
            title = "Síntomas de alarma en epidemia",
            steps = "1. Aislar al paciente.\n2. Usar mascarilla.\n3. Contactar a centro de salud."
        ))
    }
}
