#!/bin/bash

echo "═══════════════════════════════════════════════════════════"
echo "    🔍 DIAGNÓSTICO DE FIREBASE"
echo "═══════════════════════════════════════════════════════════"
echo ""

cd /home/franco-marin/Documentos/StockVentasApp

# Verificar google-services.json
if [ -f "app/google-services.json" ]; then
    echo "✅ google-services.json existe"
    PROJECT_ID=$(grep -o '"project_id": "[^"]*' app/google-services.json | cut -d'"' -f4)
    echo "   Proyecto: $PROJECT_ID"
else
    echo "❌ google-services.json NO encontrado"
fi

echo ""
echo "🔗 LINKS ÚTILES:"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""
echo "1. Firebase Console:"
echo "   https://console.firebase.google.com/project/$PROJECT_ID"
echo ""
echo "2. Firestore Database:"
echo "   https://console.firebase.google.com/project/$PROJECT_ID/firestore"
echo ""
echo "3. Authentication:"
echo "   https://console.firebase.google.com/project/$PROJECT_ID/authentication"
echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""
echo "📋 CHECKLIST:"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""
echo "En Firebase Console, verifica que:"
echo "  [ ] Authentication → Email/Password esté HABILITADO"
echo "  [ ] Firestore Database esté CREADO"
echo "  [ ] Firestore Rules permitan lectura/escritura autenticada"
echo ""
echo "En la App (Dispositivo 1):"
echo "  [ ] Tienes productos creados"
echo "  [ ] Hiciste login con Firebase"
echo "  [ ] Sincronizaste (Menú → Sincronizar Ahora)"
echo "  [ ] Esperaste 30 segundos"
echo ""
echo "En la App (Dispositivo 2):"
echo "  [ ] Hiciste login con Firebase (MISMA cuenta)"
echo "  [ ] Sincronizaste (Menú → Sincronizar Ahora)"
echo "  [ ] Esperaste 30 segundos"
echo ""
