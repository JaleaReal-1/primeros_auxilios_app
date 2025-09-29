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

        // Insertar categorías
        val id1 = categoryDao.insert(
            CategoryEntity(
                name = "Primeros auxilios básicos",
                description = "Cortes, quemaduras, fracturas, RCP básico."
            )
        ).toInt()

        val id2 = categoryDao.insert(
            CategoryEntity(
                name = "Seguridad y preparación",
                description = "Medidas preventivas, botiquín, planes."
            )
        ).toInt()

        val id3 = categoryDao.insert(
            CategoryEntity(
                name = "Primeros auxilios psicológicos",
                description = "Apoyo emocional en crisis y acompañamiento."
            )
        ).toInt()

        val id4 = categoryDao.insert(
            CategoryEntity(
                name = "Enfermedades epidémicas",
                description = "Cuidados y aislamiento en brotes."
            )
        ).toInt()

        val id5 = categoryDao.insert(
            CategoryEntity(
                name = "Accidentes en el hogar",
                description = "Caídas, intoxicaciones, descargas eléctricas."
            )
        ).toInt()

        contentDao.insert(ContentEntity(
            categoryId = id1,
            title = "Corte leve",
            steps = """
                1. Lava la herida con abundante agua y jabón para eliminar suciedad.
                2. Aplica presión con una gasa limpia para detener el sangrado.
                3. Una vez controlado, cubre la herida con una gasa estéril.
                4. Evita usar algodón, ya que puede dejar fibras dentro de la herida.
                5. Observa si presenta signos de infección (enrojecimiento o pus).
            """.trimIndent(),
            imageUrl = "https://images.unsplash.com/photo-1588776814546-46e57bba9d7c"
        ))

        contentDao.insert(ContentEntity(
            categoryId = id1,
            title = "Quemadura leve",
            steps = """
                1. Coloca la zona afectada bajo agua fría corriente durante al menos 10 minutos.
                2. No revientes ampollas ni apliques cremas caseras.
                3. Cubre con un paño limpio o gasa estéril para evitar infecciones.
                4. Si la quemadura es en cara o articulaciones, busca atención médica.
            """.trimIndent(),
            imageUrl = "https://images.unsplash.com/photo-1610143024082-1e9e1236e7a0"
        ))

        contentDao.insert(ContentEntity(
            categoryId = id1,
            title = "Fractura de brazo",
            steps = """
                1. Mantén inmóvil la extremidad afectada en la posición en la que se encuentre.
                2. Aplica frío local con una bolsa de hielo envuelta en tela.
                3. Si es posible, coloca una férula improvisada con cartón o madera.
                4. Traslada a la persona al centro médico lo antes posible.
            """.trimIndent(),
            imageUrl = "https://images.unsplash.com/photo-1603398938378-179fa9a5e2fd"
        ))

        contentDao.insert(ContentEntity(
            categoryId = id1,
            title = "RCP básico",
            steps = """
                1. Verifica que la zona sea segura para actuar.
                2. Revisa si la persona responde y si respira.
                3. Llama de inmediato a emergencias.
                4. Coloca a la persona sobre una superficie dura y comienza compresiones en el pecho.
                5. Realiza 30 compresiones rápidas y firmes en el centro del pecho.
                6. Alterna con 2 respiraciones si sabes cómo hacerlo.
                7. Continúa hasta que llegue ayuda o la persona recupere la respiración.
            """.trimIndent(),
            imageUrl = "https://images.unsplash.com/photo-1600959907703-53cf6df75f65"
        ))

        contentDao.insert(ContentEntity(
            categoryId = id1,
            title = "Hemorragia nasal",
            steps = """
                1. Mantén a la persona sentada e inclinada hacia adelante.
                2. Aprieta suavemente la parte blanda de la nariz durante 10 minutos.
                3. Coloca compresas frías en la frente o la nuca para ayudar a detener el sangrado.
                4. No inclines la cabeza hacia atrás, ya que la sangre podría ir hacia la garganta.
            """.trimIndent(),
            imageUrl = "https://images.unsplash.com/photo-1615461065841-12b2e8f7280d"
        ))

        // --- Seguridad y preparación ---
        contentDao.insert(ContentEntity(
            categoryId = id2,
            title = "Botiquín de emergencia",
            steps = """
                1. Incluye gasas, vendas, alcohol, guantes y termómetro.
                2. Añade medicamentos básicos como analgésicos y antihistamínicos.
                3. Guarda tijeras, linterna pequeña y mascarillas.
                4. Revisa la caducidad de los medicamentos cada 6 meses.
            """.trimIndent(),
            imageUrl = "https://images.unsplash.com/photo-1582719478250-c89cae4dc85b"
        ))

        contentDao.insert(ContentEntity(
            categoryId = id2,
            title = "Plan familiar de evacuación",
            steps = """
                1. Identifica las rutas seguras de salida en tu hogar.
                2. Define un punto de encuentro fuera de la casa.
                3. Enseña a todos los miembros de la familia los números de emergencia.
                4. Practica simulacros al menos dos veces al año.
            """.trimIndent(),
            imageUrl = "https://images.unsplash.com/photo-1603399308851-34e5b7a3c8ed"
        ))

        contentDao.insert(ContentEntity(
            categoryId = id2,
            title = "Mochila de emergencia",
            steps = """
                1. Agua potable y alimentos no perecederos para al menos 3 días.
                2. Linterna, radio a pilas y pilas extra.
                3. Documentos importantes en bolsas plásticas.
                4. Ropa de abrigo y manta ligera.
                5. Botiquín pequeño con medicinas personales.
            """.trimIndent(),
            imageUrl = "https://images.unsplash.com/photo-1599474924187-334a3d0c9c59"
        ))

        // --- Psicológicos ---
        contentDao.insert(ContentEntity(
            categoryId = id3,
            title = "Crisis de pánico",
            steps = """
                1. Mantén una actitud tranquila y transmite seguridad.
                2. Ayuda a la persona a controlar la respiración con inhalaciones profundas.
                3. Habla con voz calmada y pausada.
                4. Permanece acompañando hasta que la crisis ceda.
            """.trimIndent(),
            imageUrl = "https://images.unsplash.com/photo-1558981403-c5f9890e68b6"
        ))

        contentDao.insert(ContentEntity(
            categoryId = id3,
            title = "Apoyo en duelo",
            steps = """
                1. Escucha sin interrumpir ni juzgar.
                2. Permite que la persona exprese libremente sus emociones.
                3. Ofrece compañía física y afectiva sin presionar.
                4. Sugiere ayuda profesional si el dolor es muy intenso o prolongado.
            """.trimIndent(),
            imageUrl = "https://images.unsplash.com/photo-1517245386807-bb43f82c33c4"
        ))

        // --- Epidémicas ---
        contentDao.insert(ContentEntity(
            categoryId = id4,
            title = "Síntomas de epidemia",
            steps = """
                1. Reconoce fiebre, tos persistente o dificultad para respirar.
                2. Aísla al paciente en una habitación ventilada.
                3. Utiliza mascarilla al atenderlo.
                4. Llama a un centro de salud para orientación.
            """.trimIndent(),
            imageUrl = "https://images.unsplash.com/photo-1584036561584-b03c19da874c"
        ))

        contentDao.insert(ContentEntity(
            categoryId = id4,
            title = "Lavado correcto de manos",
            steps = """
                1. Moja tus manos con agua corriente.
                2. Aplica jabón suficiente.
                3. Frota palmas, dorsos, entre los dedos y uñas durante 20 segundos.
                4. Enjuaga bien y seca con papel desechable.
            """.trimIndent(),
            imageUrl = "https://images.unsplash.com/photo-1584118624012-df056829fbd1"
        ))

        // --- Hogar ---
        contentDao.insert(ContentEntity(
            categoryId = id5,
            title = "Descarga eléctrica",
            steps = """
                1. No toques a la persona si aún está en contacto con la electricidad.
                2. Desconecta la corriente desde el interruptor principal.
                3. Llama a emergencias inmediatamente.
                4. Si no respira, inicia RCP.
            """.trimIndent(),
            imageUrl = "https://images.unsplash.com/photo-1562813733-b31f71025d54"
        ))

        contentDao.insert(ContentEntity(
            categoryId = id5,
            title = "Caída en casa",
            steps = """
                1. No muevas al accidentado si hay dolor intenso o sospecha de fractura.
                2. Revisa si presenta sangrado o heridas abiertas.
                3. Aplica frío local en golpes leves.
                4. Busca atención médica en caso de mareo o pérdida de conocimiento.
            """.trimIndent(),
            imageUrl = "https://images.unsplash.com/photo-1591025207163-942350e47dbd"
        ))

        contentDao.insert(ContentEntity(
            categoryId = id5,
            title = "Intoxicación alimentaria",
            steps = """
                1. Identifica qué alimento pudo haber causado la intoxicación.
                2. No induzcas el vómito sin indicación médica.
                3. Mantén a la persona hidratada con sorbos de agua.
                4. Acude a urgencias si hay vómitos intensos, diarrea o mareos.
            """.trimIndent(),
            imageUrl = "https://images.unsplash.com/photo-1586816001966-d907f6e4e3b1"
        ))
    }
}