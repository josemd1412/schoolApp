#!/bin/bash

# Script para descargar las fuentes necesarias para el tema Midnight Architect
# Fuentes requeridas: Manrope, Inter, IBM Plex Mono

FONT_DIR="/home/josemd1412/StudioProjects/UEI-app/app/src/main/res/font"

echo "🎨 Descargando fuentes para Midnight Architect Theme..."
echo "📁 Directorio de destino: $FONT_DIR"
echo ""

# Crear directorio temporal
TEMP_DIR=$(mktemp -d)
cd "$TEMP_DIR"

echo "1️⃣ Descargando Manrope..."
# Manrope desde Google Fonts
wget -q "https://fonts.google.com/download?family=Manrope" -O manrope.zip
if [ $? -eq 0 ]; then
    unzip -q manrope.zip -d manrope
    # Copiar los pesos necesarios
    find manrope -name "*-Regular.ttf" -exec cp {} "$FONT_DIR/manrope_regular.ttf" \;
    find manrope -name "*-Medium.ttf" -exec cp {} "$FONT_DIR/manrope_medium.ttf" \;
    find manrope -name "*-SemiBold.ttf" -exec cp {} "$FONT_DIR/manrope_semibold.ttf" \;
    find manrope -name "*-Bold.ttf" -exec cp {} "$FONT_DIR/manrope_bold.ttf" \;
    find manrope -name "*-ExtraBold.ttf" -exec cp {} "$FONT_DIR/manrope_extrabold.ttf" \;
    echo "   ✅ Manrope descargado"
else
    echo "   ❌ Error descargando Manrope"
fi

echo "2️⃣ Descargando Inter..."
# Inter desde Google Fonts
wget -q "https://fonts.google.com/download?family=Inter" -O inter.zip
if [ $? -eq 0 ]; then
    unzip -q inter.zip -d inter
    # Copiar los pesos necesarios
    find inter -name "*-Regular.ttf" -exec cp {} "$FONT_DIR/inter_regular.ttf" \;
    find inter -name "*-Medium.ttf" -exec cp {} "$FONT_DIR/inter_medium.ttf" \;
    find inter -name "*-SemiBold.ttf" -exec cp {} "$FONT_DIR/inter_semibold.ttf" \;
    find inter -name "*-Bold.ttf" -exec cp {} "$FONT_DIR/inter_bold.ttf" \;
    echo "   ✅ Inter descargado"
else
    echo "   ❌ Error descargando Inter"
fi

echo "3️⃣ Descargando IBM Plex Mono..."
# IBM Plex Mono desde Google Fonts
wget -q "https://fonts.google.com/download?family=IBM+Plex+Mono" -O ibm_plex_mono.zip
if [ $? -eq 0 ]; then
    unzip -q ibm_plex_mono.zip -d ibm_plex_mono
    # Copiar los pesos necesarios
    find ibm_plex_mono -name "*-Regular.ttf" -exec cp {} "$FONT_DIR/ibm_plex_mono_regular.ttf" \;
    find ibm_plex_mono -name "*-Medium.ttf" -exec cp {} "$FONT_DIR/ibm_plex_mono_medium.ttf" \;
    find ibm_plex_mono -name "*-SemiBold.ttf" -exec cp {} "$FONT_DIR/ibm_plex_mono_semibold.ttf" \;
    find ibm_plex_mono -name "*-Bold.ttf" -exec cp {} "$FONT_DIR/ibm_plex_mono_bold.ttf" \;
    echo "   ✅ IBM Plex Mono descargado"
else
    echo "   ❌ Error descargando IBM Plex Mono"
fi

# Limpiar directorio temporal
cd - > /dev/null
rm -rf "$TEMP_DIR"

echo ""
echo "✅ Proceso completado!"
echo "📋 Fuentes instaladas en: $FONT_DIR"
echo ""
echo "🔍 Verificando fuentes instaladas:"
ls -lh "$FONT_DIR" | grep -E "(manrope|inter|ibm_plex_mono)" | awk '{print "   " $9 " (" $5 ")"}'

echo ""
echo "🎉 ¡Listo! Ahora sincroniza el proyecto en Android Studio (File > Sync Project with Gradle Files)"
