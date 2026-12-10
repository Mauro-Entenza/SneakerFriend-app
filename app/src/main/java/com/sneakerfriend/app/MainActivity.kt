package com.sneakerfriend.app

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.sneakerfriend.app.databinding.ActivityMainBinding
import com.sneakerfriend.app.notificaciones.NotificadorMensajes
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Actividad única de la app. Contiene la barra superior, la barra inferior y el
 * contenedor donde se van mostrando las pantallas (fragments) del nav_graph.
 * Además, con la app abierta comprueba cada 15 s si hay mensajes nuevos.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private lateinit var appBarConfiguration: AppBarConfiguration

    private val session = ServiceLocator.sessionManager
    private val monitor = ServiceLocator.monitorMensajes

    /** Pantallas en las que no se muestra la barra inferior. */
    private val pantallasSinBarra = setOf(
        R.id.loginFragment,
        R.id.registroFragment,
        R.id.configurarPerfilFragment,
        R.id.chatFragment
    )

    /** Pantallas con cabecera propia: no muestran la barra superior. */
    private val pantallasSinTitulo = setOf(
        R.id.loginFragment,
        R.id.inicioFragment,
        R.id.miPerfilFragment
    )

    /** Android 13+: el usuario tiene que aceptar las notificaciones. */
    private val pedirPermisoNotificaciones =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* nada que hacer */ }
    private var permisoPedido = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        val navHost = supportFragmentManager.findFragmentById(R.id.nav_host) as NavHostFragment
        navController = navHost.navController

        // Si hay sesión guardada se empieza en Inicio; si no, en el login.
        val grafo = navController.navInflater.inflate(R.navigation.nav_graph)
        grafo.setStartDestination(
            if (session.estaLogueado()) R.id.inicioFragment else R.id.loginFragment
        )
        navController.graph = grafo

        // Pantallas "raíz": no muestran la flecha de volver atrás
        appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.loginFragment,
                R.id.configurarPerfilFragment,
                R.id.inicioFragment,
                R.id.buscarFragment,
                R.id.acuerdosFragment,
                R.id.chatsFragment,
                R.id.miPerfilFragment
            )
        )
        setupActionBarWithNavController(navController, appBarConfiguration)
        binding.barraInferior.setupWithNavController(navController)

        navController.addOnDestinationChangedListener { _, destino, _ ->
            binding.barraInferior.isVisible = destino.id !in pantallasSinBarra
            binding.toolbar.isVisible = destino.id !in pantallasSinTitulo
            if (destino.id == R.id.inicioFragment) pedirPermisoSiHaceFalta()
        }

        // Si la API responde 401 (token caducado), se vuelve al login
        session.sesionExpirada.observe(this) { evento ->
            evento.obtenerSiNoGestionado()?.let {
                monitor.reiniciar()
                if (navController.currentDestination?.id != R.id.loginFragment) {
                    Toast.makeText(this, R.string.sesion_expirada, Toast.LENGTH_LONG).show()
                    navController.navigate(R.id.action_global_login)
                }
            }
        }

        // Contador rojo de mensajes sin leer en la pestaña Chats
        monitor.totalSinLeer.observe(this) { total ->
            val insignia = binding.barraInferior.getOrCreateBadge(R.id.chatsFragment)
            insignia.isVisible = total > 0
            insignia.number = total
        }

        // Con la app en pantalla, se comprueban los mensajes cada 15 segundos
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    if (session.estaLogueado()) monitor.actualizar()
                    delay(INTERVALO_MS)
                }
            }
        }

        if (savedInstanceState == null) abrirChatDesdeNotificacion(intent)
    }

    /** La app ya estaba abierta y el usuario toca una notificación. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        abrirChatDesdeNotificacion(intent)
    }

    private fun abrirChatDesdeNotificacion(intent: Intent?) {
        val acuerdoId = intent?.getLongExtra(NotificadorMensajes.EXTRA_ACUERDO_ID, -1L) ?: -1L
        if (acuerdoId <= 0 || !session.estaLogueado()) return
        intent?.removeExtra(NotificadorMensajes.EXTRA_ACUERDO_ID)
        navController.navigate(R.id.action_global_chat, bundleOf("acuerdoId" to acuerdoId))
    }

    private fun pedirPermisoSiHaceFalta() {
        if (permisoPedido || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (ServiceLocator.notificador.permitido()) return
        permisoPedido = true
        pedirPermisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    override fun onSupportNavigateUp(): Boolean =
        navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()

    private companion object {
        const val INTERVALO_MS = 15_000L
    }
}
