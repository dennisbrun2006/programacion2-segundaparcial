# 📱 Gestor de Clientes – Proyecto Programación II (Segundo Parcial)

**Repositorio:** `programacion2-segundaparcial`  
**Autor:** Dennis Brunaga  
**Nombre de la aplicación:** Gestor de Clientes  
**Plataforma:** Android – Kotlin

---

## 📌 Descripción general del sistema

Gestor de Clientes es una aplicación móvil desarrollada para registrar información de clientes junto con fotografías tomadas desde la cámara del dispositivo, y enviar estos datos a un servidor web remoto utilizando Retrofit.

Está orientada a la recolección de datos en campo, permitiendo que cada registro quede almacenado localmente y se sincronice automáticamente cuando haya conexión.

---

## ✅ Funcionalidades desarrolladas

✔ **Registro de cliente**
- Cédula
- Nombre
- Dirección
- Teléfono

✔ **Captura de imágenes y carga de archivos**
- Toma de 3 fotografías con la cámara
- Vista previa dentro de la app
- Carga de archivos enviados al servidor en formato .zip

✔ **Envío de datos al servidor**
- Los datos y fotos se envían en formato JSON + multipart
- Servicio web implementado con Retrofit
- **URL base de envío:**  
  `https://webhook.site/3362f0c3-80a2-4d79-8dea-18bd52cbc9e0/`

✔ **Registro de Logs**
- Cada envío genera un log local (fecha, hora, CI del cliente y estado)
- Todos los logs pueden visualizarse dentro de la app

✔ **Tarea automática con WorkManager**
- Cada 5 minutos la app intenta sincronizar los registros pendientes
- Si el servidor responde correctamente, los logs enviados se eliminan

✔ **Diseño e interfaz**
- Modo oscuro
- Botones organizados y diseño limpio
- Ícono personalizado

---

## 🛠 Tecnologías utilizadas
- Kotlin
- Retrofit (API REST)
- Room (Base de datos local SQLite)
- WorkManager
- AndroidX
- Camera (Intent nativa)
- Material Design

---

## 📦 Entrega
El APK puede instalarse en cualquier dispositivo Android compatible.  
Al presionar *Enviar*, los registros llegan al servidor configurado en https://webhook.site/3362f0c3-80a2-4d79-8dea-18bd52cbc9e0/, accesible desde cualquier navegador sin configuración adicional.

---

## ✅ Créditos
**Desarrollado por:** *Dennis Brunaga*  
**Materia:** Programación II – Segundo Parcial  
