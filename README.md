# Mínimo 2 – Consulta (POST /question)

**Android** (rama `pol/minimo2-min`) · **Backend** ([DSA-Proyecto](https://github.com/PolMC100/DSA-Proyecto), rama `pol/minimo2`)

## Implementado
- **T1:** `QuestionActivity` (botón "Enviar consulta" del menú) con formulario título, mensaje y sender. Envía `{date, title, message, sender}` con Retrofit.
- **T2:** ruta dummy `POST /question` en `JuegoService`: imprime la consulta y responde `201`. Sin base de datos.

## Funciona
Probado en emulador con el servidor en local: la app muestra "Consulta enviada" y el servidor imprime la consulta.

## Cómo probar
1. Backend: `mvn exec:java`.
2. La app apunta a `http://10.0.2.2:8080/dsaApp/` (el PC desde el emulador).
3. Android 17: conceder a mano el permiso de red local (`ACCESS_LOCAL_NETWORK`) en Ajustes → Aplicaciones → Permisos.
