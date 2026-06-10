package com.cecar.smartbook.data.repository

import com.cecar.smartbook.data.remote.request.users.CreateUserRequest
import com.cecar.smartbook.data.remote.request.users.UpdateUserRequest
import com.cecar.smartbook.data.remote.services.UserServiceImpl
import com.cecar.smartbook.domain.model.Profile
import com.cecar.smartbook.domain.model.User
import com.cecar.smartbook.domain.repository.UserRepository

class UserRepositoryImpl :
    UserRepository {

    private val service =
        UserServiceImpl()

    override suspend fun getUsers():
            List<User> {

        return service
            .getUsers()
            .map { dto ->

                User(

                    id = dto.id,

                    identificacion =
                        dto.identificacion,

                    nombres =
                        dto.nombres,

                    email =
                        dto.email,

                    rol =
                        dto.rol,

                    activo =
                        dto.activo
                )
            }
    }

    override suspend fun getProfile():
            Profile {

        val dto =
            service.getProfile()

        return Profile(

            id = dto.id,

            nombres =
                dto.nombres,

            email =
                dto.email,

            rol =
                dto.rol
        )
    }

    override suspend fun createUser(
        identificacion: String,
        nombres: String,
        email: String,
        password: String,
        rol: Int
    ): String {

        val response =
            service.createUser(

                CreateUserRequest(

                    identificacion =
                        identificacion,

                    nombres =
                        nombres,

                    email =
                        email,

                    password =
                        password,

                    rol =
                        rol
                )
            )

        return response.mensaje
    }

    override suspend fun updateUser(
        id: Int,
        nombres: String,
        email: String,
        rol: Int,
        activo: Boolean
    ): String {

        val response =
            service.updateUser(

                id = id,

                request = UpdateUserRequest(

                    nombres = nombres,

                    email = email,

                    rol = rol,

                    activo = activo
                )
            )

        return response.mensaje
    }

    override suspend fun changeUserStatus(
        id: Int
    ): String {

        return service
            .changeUserStatus(id)
            .mensaje
    }
}