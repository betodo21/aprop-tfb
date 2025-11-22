package com.aprop

object InfoContent {
    // uso 'val' simple para evitar el error de 'const' si el compilador se queja
    val terminos = """
Aprop – Términos y Condiciones

1. Uso del servicio: la app conecta usuarios con profesionales.
2. Responsabilidades: cada parte es responsable de su actuación.
3. Reservas y cancelaciones: según política del profesional.
4. Limitación de responsabilidad: la app es intermediaria.
5. Contacto: soporte@aprop.app
""".trimIndent()

    val privacidad = """
Política de Privacidad

• Datos: nombre, email, teléfono y ubicación aproximada.
• Finalidad: prestar el servicio de conexión y reserva.
• Base legal: consentimiento y ejecución del servicio.
• Derechos: acceso, rectificación, supresión, oposición, portabilidad.
• Contacto: soporte@aprop.app
""".trimIndent()

    val contacto = """
Contáctanos

Email: soporte@aprop.app
WhatsApp: +34 600 000 000
Horario: L–V 9:00–18:00
""".trimIndent()

    val acerca = """
Acerca de Aprop

Tu puente entre necesidad y solución.
Versión 1.0.0
""".trimIndent()
}
