package com.mypackage.uei_app.data.service

import com.mypackage.uei_app.data.EmailStorage
import com.mypackage.uei_app.data.datasource.FirebaseAuthDataSource
import com.mypackage.uei_app.data.models.AuthUser
import com.mypackage.uei_app.data.repositories.UserRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

class SessionService(
    private val authDataSource: FirebaseAuthDataSource,
    private val userRepository: UserRepository,
    private val emailStorage : EmailStorage
) {
    /*
    * Nota: Hay escenarios puntuales que AuthUser encapsula respecto a la autenticación
    * Observar que:
    *   -Al iniciar la app, el usuario puede o no estar autenticado. Si lo está, entonces
    *       Esta función retornará un AuthUser con un id válido
    *   -Si el usuario no está autenticado, hay dos posibles escenarios:
    *       -El usuario ha abierto la app de manera manual: Entonces es un usuario que está por
    *           iniciar el flujo de envio de email
    *       -El usuario abrió la app desde un link: Si el usuario abrió la app usando un link
    *           y no está autenticado, eso quiere decir que está en el flujo de confirmar su identidad
    *           Entonces hay dos casos más:
    *           -El usuario abrió el link en el mismo dispositivo: El flujo continúa normal con la autenticación
    *           -El usuario abrió el link desde otro dispositivo (teléfono): La app no encontrará el email
    *           guardado en el dispositivo. Se le tiene que solicitar al usuario su email para confirmar
    *           su identidad y proseguir con el flujo normal de confirmación
    * */
    val _linkSaved: MutableStateFlow<String?> = MutableStateFlow(null)

    /*
    * Si el usuario no tiene sesión activa en firebase, retorna
    * */
    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeCurrentUser(): Flow<AuthUser?> =
        authDataSource
            .observeCurrentUser()
            .flatMapLatest { firebaseUser ->
                if (firebaseUser != null) {
                    //Entonces si hay una sessión activa. Trata de buscar si tiene perfil
                    userRepository.observeUser(firebaseUser.uid)
                        .map { user ->
                            println(user)
                            AuthUser(
                                uid = firebaseUser.uid,
                                hasProfile = user != null,  //Caso usuario sin perfil
                                hasEmailStored = false  //No debería haber email, pues está autenticado
                            )
                        }
                }else{
                    //No hay sesión activa. Trata de buscar si hay un email guardado en
                    //el cache del dispositivo
                    // Para ello, combina el flujo de emailStorage con el de _linkSaved
                    combine(
                        _linkSaved,
                        emailStorage.observeEmail()
                    ){link, email ->
                        //Si hay un link guardado y también email ...
                        if( link != null && email != null){
                            AuthUser(
                                uid = null,
                                hasProfile = false,
                                hasEmailStored = true
                            )
                        }else if(link != null){
                            //Si solo hay link, entonces ...
                            AuthUser(
                                uid = null,
                                hasProfile = false,
                                hasEmailStored = false
                            )
                        }else{
                            //Si no hay ni link y estamos no autenticados por firebase,
                            // entonces es el caso de no autenticación
                            null
                        }
                    }
                }
            }
            .distinctUntilChanged()

    fun saveLink(link: String){
        _linkSaved.value = link
    }


    suspend fun sendEmailTo(email:String) {
        //Envia el email
        authDataSource.sendLink(email)
        //Y procede a guardarlo en el localStorage
        emailStorage.saveEmail(email)
    }

    suspend fun signIn(){
        val link = _linkSaved.value?:error("SessionService.signIn: Link not found")
        //Obtén el email
        val email = emailStorage.getStoredEmail()?: error("SessionService.signIn : No email found")
        //Inicia la autenticación
        authDataSource.signIn(email,link)
        //Elimina el email del caché
        emailStorage.clearEmail()
    }

    suspend fun signIn(email : String){
        val link = _linkSaved.value?:error("SessionService.signIn: Link not found")
        //Inicia la autenticación
        authDataSource.signIn(email,link)
        //Elimina el email del caché
        emailStorage.clearEmail()
    }

    suspend fun createUserProfile(userId: String, username : String)
        = userRepository.createUser(userId,username)

    /**
     * Autentica al usuario con Google usando el idToken
     * El usuario autenticado será observado automáticamente por observeCurrentUser()
     * @param idToken Token de ID de Google
     * @throws Exception si la autenticación falla
     */
    suspend fun signInWithGoogle(idToken: String) {
        authDataSource.signInWithGoogle(idToken)
        // No es necesario hacer nada más aquí, el flow de observeCurrentUser()
        // detectará automáticamente el cambio de estado de autenticación
    }

    fun signOut(){
        authDataSource.signOut()
    }
}