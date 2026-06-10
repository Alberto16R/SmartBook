package com.cecar.smartbook.data.remote.api

object ApiRoutes {
    private const val AUTH = "api/Seguridad"
    const val LOGIN = "$AUTH/iniciar-sesion"
    const val FORGOT_PASSWORD = "$AUTH/solicitar-restablecimiento"
    const val RESET_PASSWORD = "$AUTH/restablecer-contrasena"
    const val DASHBOARD = "api/Dashboard"
    const val CLIENTS = "api/Clientes"
    const val BOOKS = "api/Libros"
    const val LOTS = "api/Lotes"
    const val INVENTORY = "api/Inventarios"
    const val SALES = "api/Ventas"
    const val USERS = "api/Usuarios"
    const val INCOMES = "api/Ingresos"
}
