# 🔐 GUÍA RÁPIDA - GESTIÓN DE USUARIOS

**Fecha:** 21 de Noviembre, 2024  
**Estado:** ✅ SISTEMA COMPLETO AL 100%

---

## 🚀 INICIO RÁPIDO

### PASO 1: Instalar Nueva Versión
```bash
# Desinstalar versión anterior
adb uninstall com.stockventas

# Instalar nueva versión (con fix de admin)
cd /home/franco-marin/Documentos/StockVentasApp
adb install app/build/outputs/apk/debug/app-debug.apk
```

### PASO 2: Login Como Admin
```
Usuario: admin
Contraseña: admin123
```

### PASO 3: Crear Usuarios
1. Menu (⋮) → **"Gestionar Usuarios"**
2. Click botón **"+"** (flotante)
3. Llenar formulario:
   - **Username:** (único, sin espacios)
   - **Nombre completo:** Nombre del empleado
   - **Email:** (opcional)
   - **Rol:** ADMIN / SUPERVISOR / VENDEDOR
   - **Contraseña:** (mínimo 4 caracteres)
4. Click **"Guardar"**

---

## 👥 ROLES DISPONIBLES

### 🔴 ADMIN (Administrador)
**Acceso:** TOTAL - 23/23 permisos

✅ **Puede hacer:**
- TODO sin restricciones
- Gestionar usuarios
- Ver registros de actividad
- Crear/restaurar backups
- Eliminar ventas
- Gestionar configuración

❌ **No puede:** Nada está bloqueado

**Ideal para:** Dueño del negocio

---

### 🟡 SUPERVISOR
**Acceso:** OPERATIVO - 12/23 permisos

✅ **Puede hacer:**
- Ver y gestionar productos
- Crear ventas (no eliminar)
- Ver y gestionar clientes
- Ver reportes y analytics
- Gestionar caja
- Ver proveedores
- Ver registro de actividad

❌ **No puede:**
- Gestionar usuarios
- Eliminar ventas
- Crear/restaurar backups
- Gestionar proveedores
- Cambiar configuración

**Ideal para:** Gerente o encargado de turno

---

### 🟢 VENDEDOR
**Acceso:** BÁSICO - 6/23 permisos

✅ **Puede hacer:**
- Ver dashboard
- Ver productos (solo lectura)
- Crear ventas
- Ver ventas
- Ver clientes (solo lectura)
- Gestionar caja

❌ **No puede:**
- Crear/editar productos
- Ver reportes avanzados
- Gestionar usuarios
- Ver registros de actividad
- Eliminar nada

**Ideal para:** Empleados de mostrador

---

## 📋 EJEMPLO DE USO

### Crear Vendedor:
```
Username: juan.perez
Nombre: Juan Pérez
Email: juan@gmail.com (opcional)
Rol: VENDEDOR
Contraseña: 1234
```

### Crear Supervisor:
```
Username: maria.lopez
Nombre: María López
Email: maria@gmail.com (opcional)
Rol: SUPERVISOR
Contraseña: supervisor123
```

---

## 🔄 GESTIÓN DE USUARIOS

### Ver Usuarios:
- Menu → Gestionar Usuarios
- Lista de todos los usuarios
- Indicador de quién está activo

### Editar Usuario:
- Click en un usuario
- Modificar datos
- Guardar

### Activar/Desactivar Usuario:
- Click en usuario
- Toggle "Activo"
- Usuarios inactivos no pueden hacer login

### Resetear Contraseña:
- Click en usuario
- "Resetear Contraseña"
- Se genera nueva contraseña automática
- Anotar y darla al usuario

### Eliminar Usuario:
- Click en usuario
- "Eliminar Usuario"
- Confirmar

⚠️ **Nota:** No puedes desactivar tu propio usuario

---

## 🔐 REGISTRO DE ACTIVIDADES

**Ver registro:**
- Menu → Registro de Actividades
- Solo ADMIN y SUPERVISOR

**Qué se registra:**
- ✅ Login/Logout
- ✅ Crear/Editar/Eliminar registros
- ✅ Ventas realizadas
- ✅ Cambios en caja
- ✅ Backups creados/restaurados

---

## 🎯 CASOS DE USO REALES

### Caso 1: Negocio con Turnos
```
Turno Mañana (8am - 2pm):
- Usuario: vendedor1
- Rol: VENDEDOR
- Hace ventas y cobra

Turno Tarde (2pm - 8pm):
- Usuario: vendedor2
- Rol: VENDEDOR
- Hace ventas y cobra

Dueño:
- Usuario: admin
- Rol: ADMIN
- Revisa reportes al final del día
```

### Caso 2: Negocio con Sucursales
```
Sucursal 1:
- Usuario: gerente1
- Rol: SUPERVISOR
- Gestiona productos y empleados

Sucursal 2:
- Usuario: gerente2
- Rol: SUPERVISOR
- Gestiona productos y empleados

Oficina Central:
- Usuario: admin
- Rol: ADMIN
- Ve reportes de ambas sucursales
```

---

## ✅ CHECKLIST INICIAL

Para configurar tu negocio:

1. [ ] Instalar app nueva (con fix admin)
2. [ ] Login como admin/admin123
3. [ ] Crear usuario SUPERVISOR (si tienes gerente)
4. [ ] Crear usuarios VENDEDOR (uno por empleado)
5. [ ] Probar login con cada usuario
6. [ ] Verificar que cada uno vea solo lo que debe

---

## 🔒 SEGURIDAD

✅ **Implementado:**
- Contraseñas hasheadas (SHA-256)
- Sesión persistente por usuario
- Validación de permisos en cada acción
- Registro completo de actividades
- Usuarios pueden activarse/desactivarse

⚠️ **Importante:**
- Cambia la contraseña de admin después de instalar
- No compartas las contraseñas entre empleados
- Revisa el registro de actividades regularmente

---

## 🐛 TROUBLESHOOTING

### "No puedo ver Gestionar Usuarios"
**Solución:** Solo ADMIN puede gestionar usuarios. Verifica tu rol.

### "Usuario o contraseña incorrectos"
**Solución:** 
1. Verifica que el usuario esté ACTIVO
2. Confirma la contraseña
3. Si olvidaste contraseña, resetéala desde admin

### "No tengo permiso para..."
**Solución:** Tu rol no tiene ese permiso. Contacta al admin.

---

## 📞 COMANDOS ÚTILES

```bash
# Ver APK instalada
adb shell pm list packages | grep stockventas

# Ver logs en tiempo real
adb logcat | grep StockVentas

# Limpiar datos de la app (resetear todo)
adb shell pm clear com.stockventas
```

---

## 🎊 ¡LISTO!

Tu sistema multi-usuario está **100% funcional**.

Ahora puedes:
- ✅ Crear usuarios con diferentes roles
- ✅ Asignar permisos específicos
- ✅ Rastrear todas las actividades
- ✅ Gestionar tu equipo de trabajo

**¡A usar la app en tu negocio!** 🚀

---

**Última actualización:** 21 de Noviembre, 2024 02:00 UTC
