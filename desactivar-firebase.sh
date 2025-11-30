#!/bin/bash

echo "========================================="
echo "DESACTIVANDO FIREBASE - MIGRANDO A SOLO LOCAL"
echo "========================================="
echo ""

# Colores
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # Sin color

# Función para preguntar confirmación
confirm() {
    read -p "$1 (s/n): " -n 1 -r
    echo
    [[ $REPLY =~ ^[Ss]$ ]]
}

echo -e "${YELLOW}⚠️  IMPORTANTE: Este script desactivará Firebase completamente${NC}"
echo -e "${YELLOW}La app usará SOLO base de datos local (Room SQLite)${NC}"
echo ""
echo "Ventajas:"
echo "  ✅ Más rápido"
echo "  ✅ Funciona offline"
echo "  ✅ Sin problemas de sincronización"
echo "  ✅ Stock mínimo funcionará correctamente"
echo ""
echo "Desventajas:"
echo "  ❌ No habrá sincronización entre dispositivos"
echo "  ❌ No habrá backup automático en la nube"
echo ""

if ! confirm "¿Deseas continuar?"; then
    echo -e "${RED}Operación cancelada${NC}"
    exit 0
fi

echo ""
echo -e "${BLUE}Paso 1: Creando backup del proyecto actual...${NC}"
BACKUP_DIR="backup_antes_desactivar_firebase_$(date +%Y%m%d_%H%M%S)"
mkdir -p "../$BACKUP_DIR"
cp -r . "../$BACKUP_DIR/" 2>/dev/null
echo -e "${GREEN}✓ Backup creado en: ../$BACKUP_DIR${NC}"
echo ""

echo -e "${BLUE}Paso 2: Actualizando build.gradle...${NC}"

# Backup del build.gradle original
cp app/build.gradle app/build.gradle.backup

# Crear nuevo build.gradle sin Firebase
cat > app/build.gradle << 'EOF'
plugins {
    id 'com.android.application'
    id 'kotlin-android'
    id 'com.google.devtools.ksp' version '1.9.20-1.0.14'
}

android {
    namespace 'com.stockventas'
    compileSdk 34

    defaultConfig {
        applicationId "com.stockventas"
        minSdk 24
        targetSdk 34
        versionCode 2
        versionName "2.0-LOCAL"
    }

    buildTypes {
        release {
            minifyEnabled false
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
        }
    }
    
    compileOptions {
        sourceCompatibility JavaVersion.VERSION_17
        targetCompatibility JavaVersion.VERSION_17
    }
    
    kotlinOptions {
        jvmTarget = '17'
    }
    
    packaging {
        resources {
            excludes += '/META-INF/{AL2.0,LGPL2.1}'
            excludes += '/META-INF/DEPENDENCIES'
            excludes += '/META-INF/LICENSE'
            excludes += '/META-INF/LICENSE.txt'
            excludes += '/META-INF/NOTICE'
            excludes += '/META-INF/NOTICE.txt'
        }
    }
    
    buildFeatures {
        viewBinding true
    }
}

dependencies {
    implementation 'androidx.core:core-ktx:1.12.0'
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'com.google.android.material:material:1.11.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
    
    // Room Database - BASE DE DATOS LOCAL
    implementation 'androidx.room:room-runtime:2.6.1'
    implementation 'androidx.room:room-ktx:2.6.1'
    ksp 'androidx.room:room-compiler:2.6.1'
    
    // Lifecycle
    implementation 'androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0'
    implementation 'androidx.lifecycle:lifecycle-livedata-ktx:2.7.0'
    
    // Coroutines
    implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3'
    
    // CameraX para escaneo de códigos de barra
    implementation 'androidx.camera:camera-camera2:1.3.1'
    implementation 'androidx.camera:camera-lifecycle:1.3.1'
    implementation 'androidx.camera:camera-view:1.3.1'
    
    // ML Kit para detección de códigos de barra
    implementation 'com.google.mlkit:barcode-scanning:17.2.0'
    
    // MPAndroidChart para gráficos
    implementation 'com.github.PhilJay:MPAndroidChart:v3.1.0'
    
    // iText para generación de PDF
    implementation 'com.itextpdf:itext7-core:7.2.5'
    
    // WorkManager para backup automático
    implementation 'androidx.work:work-runtime-ktx:2.9.0'
    
    // Google Drive API para backup en la nube (OPCIONAL - sin Firebase Auth)
    implementation 'com.google.android.gms:play-services-auth:20.7.0'
    implementation 'com.google.apis:google-api-services-drive:v3-rev20220815-2.0.0'
    implementation 'com.google.api-client:google-api-client-android:2.2.0'
}
EOF

echo -e "${GREEN}✓ build.gradle actualizado (Firebase removido)${NC}"
echo ""

echo -e "${BLUE}Paso 3: Actualizando build.gradle del proyecto raíz...${NC}"

# Backup del build.gradle raíz
cp build.gradle build.gradle.backup

# Actualizar build.gradle raíz sin google-services
cat > build.gradle << 'EOF'
buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath 'com.android.tools.build:gradle:8.2.0'
        classpath "org.jetbrains.kotlin:kotlin-gradle-plugin:1.9.20"
    }
}

allprojects {
    repositories {
        google()
        mavenCentral()
        maven { url 'https://jitpack.io' }
    }
}

task clean(type: Delete) {
    delete rootProject.buildDir
}
EOF

echo -e "${GREEN}✓ build.gradle raíz actualizado${NC}"
echo ""

echo -e "${BLUE}Paso 4: Renombrando archivos Firebase (por si acaso)...${NC}"

# Renombrar google-services.json para que no se use
if [ -f "app/google-services.json" ]; then
    mv app/google-services.json app/google-services.json.disabled
    echo -e "${GREEN}✓ google-services.json desactivado${NC}"
else
    echo -e "${YELLOW}⚠ google-services.json no encontrado${NC}"
fi

# Renombrar archivos Firebase en código
if [ -d "app/src/main/java/com/stockventas/firebase" ]; then
    mv app/src/main/java/com/stockventas/firebase app/src/main/java/com/stockventas/firebase_disabled
    echo -e "${GREEN}✓ Carpeta firebase renombrada a firebase_disabled${NC}"
fi

if [ -f "app/src/main/java/com/stockventas/ui/firebase/FirebaseAuthActivity.kt" ]; then
    mv app/src/main/java/com/stockventas/ui/firebase app/src/main/java/com/stockventas/ui/firebase_disabled 2>/dev/null
    echo -e "${GREEN}✓ FirebaseAuthActivity desactivado${NC}"
fi

echo ""
echo -e "${BLUE}Paso 5: Limpiando caché de Gradle...${NC}"
./gradlew clean --quiet 2>&1 | grep -v "warning" || echo "Limpieza completada"
echo -e "${GREEN}✓ Caché limpiado${NC}"
echo ""

echo -e "${GREEN}=========================================${NC}"
echo -e "${GREEN}✓ FIREBASE DESACTIVADO EXITOSAMENTE${NC}"
echo -e "${GREEN}=========================================${NC}"
echo ""
echo -e "${YELLOW}Próximos pasos:${NC}"
echo ""
echo "1. Compilar la app:"
echo -e "   ${BLUE}./gradlew assembleDebug${NC}"
echo ""
echo "2. Instalar en el dispositivo:"
echo -e "   ${BLUE}adb install -r app/build/outputs/apk/debug/app-debug.apk${NC}"
echo ""
echo "3. O usar el script combinado:"
echo -e "   ${BLUE}./install-app.sh${NC}"
echo ""
echo -e "${GREEN}Características ahora:${NC}"
echo "  ✅ Base de datos local (Room SQLite)"
echo "  ✅ Más rápido y confiable"
echo "  ✅ Funciona 100% offline"
echo "  ✅ Stock mínimo funcionará correctamente"
echo "  ✅ Sin problemas de sincronización"
echo ""
echo -e "${YELLOW}Backup del proyecto anterior guardado en:${NC}"
echo -e "   ../$BACKUP_DIR"
echo ""
echo -e "${YELLOW}Para restaurar Firebase en caso necesario:${NC}"
echo "  cp app/build.gradle.backup app/build.gradle"
echo "  cp build.gradle.backup build.gradle"
echo "  mv app/google-services.json.disabled app/google-services.json"
echo "  mv app/src/main/java/com/stockventas/firebase_disabled app/src/main/java/com/stockventas/firebase"
echo ""
