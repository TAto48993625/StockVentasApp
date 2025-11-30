# 🔥 GUÍA FIREBASE - PASO A PASO

## 🌐 PASO 1: ABRIR FIREBASE
1. Abre tu navegador
2. Ve a: **https://console.firebase.google.com**
3. Inicia sesión con tu Gmail

---

## 🆕 PASO 2: CREAR PROYECTO
4. Click en **"Agregar proyecto"** o **"Add project"**
5. Nombre del proyecto: **StockVentasApp**
6. Click **"Continuar"**

---

## 📊 PASO 3: GOOGLE ANALYTICS
7. Desactiva Google Analytics (opcional)
8. Click **"Crear proyecto"**
9. Espera 30 segundos

---

## ✅ PASO 4: PROYECTO LISTO
10. Click **"Continuar"**

---

## 📱 PASO 5: AGREGAR APP ANDROID
11. Click en el ícono de **ANDROID** (robot verde)

---

## 📋 PASO 6: REGISTRAR APP
12. Nombre del paquete: **com.stockventas**
13. Apodo (opcional): **StockVentas**
14. Click **"Registrar app"**

---

## 📥 PASO 7: DESCARGAR ARCHIVO ← ¡MUY IMPORTANTE!
15. Click en **"Descargar google-services.json"**
16. El archivo se descarga a tu carpeta **Descargas**
17. Click **"Siguiente"** → **"Siguiente"** → **"Continuar a la consola"**

---

## 🔐 PASO 8: HABILITAR AUTHENTICATION
18. Menú izquierdo → **"Authentication"**
19. Click **"Get started"**
20. Click en **"Email/Password"**
21. **Activa el switch**
22. Click **"Guardar"**

---

## 💾 PASO 9: CREAR FIRESTORE DATABASE
23. Menú izquierdo → **"Firestore Database"**
24. Click **"Create database"**
25. Selecciona **"Production mode"** → **"Next"**
26. Selecciona tu ubicación (ej: southamerica-east1) → **"Enable"**
27. Espera 1 minuto

---

## 📦 PASO 10: HABILITAR STORAGE
28. Menú izquierdo → **"Storage"**
29. Click **"Get started"**
30. **"Production mode"** → **"Next"** → **"Done"**

---

## 📂 PASO 11: COPIAR ARCHIVO AL PROYECTO

**Opción A - Desde terminal:**
```bash
cp ~/Descargas/google-services.json /home/franco-marin/Documentos/StockVentasApp/app/
```

**Opción B - Con explorador de archivos:**
1. Abre tu carpeta **"Descargas"**
2. Busca el archivo **"google-services.json"**
3. Cópialo (Ctrl+C)
4. Ve a: **/home/franco-marin/Documentos/StockVentasApp/app/**
5. Pégalo ahí (Ctrl+V)

---

## ✅ PASO 12: VERIFICAR

Ejecuta en terminal:
```bash
ls -la /home/franco-marin/Documentos/StockVentasApp/app/google-services.json
```

Si ves el archivo → **¡LISTO!** ✅

---

## 🎉 TERMINASTE

Cuando hayas completado todos los pasos, escribe **"listo"** en el chat y comenzaré a implementar toda la sincronización automáticamente.

---

**Fecha:** 21 de Noviembre, 2024
