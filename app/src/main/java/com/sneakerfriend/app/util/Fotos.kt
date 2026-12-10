package com.sneakerfriend.app.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.isVisible
import coil.dispose
import coil.load
import com.sneakerfriend.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max

/** Fotos de perfil: mostrarlas y prepararlas antes de subirlas. */
object Fotos {

    /** Lado mayor de la foto que se sube, en píxeles: de sobra para un avatar y pesa poco. */
    private const val LADO_MAXIMO = 720
    private const val CALIDAD_JPG = 85

    /** La API devuelve rutas relativas ("api/usuarios/3/foto?v=…"): aquí se completa con el servidor. */
    fun urlCompleta(fotoUrl: String?): String? = fotoUrl?.let { BuildConfig.API_BASE_URL + it }

    /**
     * Pinta un avatar: debajo la inicial, encima la foto si la hay.
     * Si la foto no carga, se oculta y queda la inicial.
     */
    fun mostrarAvatar(foto: ImageView, inicial: TextView, nombre: String?, fotoUrl: String?) {
        inicial.text = Formato.inicial(nombre)
        val url = urlCompleta(fotoUrl)
        if (url == null) {
            foto.dispose()
            foto.setImageDrawable(null)
            foto.isVisible = false
            return
        }
        foto.isVisible = true
        foto.load(url) {
            listener(onError = { _, _ -> foto.isVisible = false })
        }
    }

    /**
     * Lee la imagen elegida, la reduce a LADO_MAXIMO y la convierte a JPG.
     * En Android 9+ ImageDecoder respeta además el giro de la foto (EXIF).
     */
    suspend fun preparar(context: Context, uri: Uri): ByteArray = withContext(Dispatchers.IO) {
        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val origen = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(origen) { decoder, info, _ ->
                val escala = escala(info.size.width, info.size.height)
                decoder.setTargetSize(
                    (info.size.width * escala).toInt().coerceAtLeast(1),
                    (info.size.height * escala).toInt().coerceAtLeast(1)
                )
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } else {
            decodificarAntiguo(context, uri)
        }

        ByteArrayOutputStream().use { salida ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, CALIDAD_JPG, salida)
            salida.toByteArray()
        }
    }

    private fun escala(ancho: Int, alto: Int): Float {
        val mayor = max(ancho, alto)
        return if (mayor > LADO_MAXIMO) LADO_MAXIMO.toFloat() / mayor else 1f
    }

    /** Android 8: se lee primero el tamaño para no cargar en memoria una foto enorme. */
    private fun decodificarAntiguo(context: Context, uri: Uri): Bitmap {
        val resolver = context.contentResolver
        val opciones = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opciones) }

        var muestreo = 1
        while (max(opciones.outWidth, opciones.outHeight) / (muestreo * 2) >= LADO_MAXIMO) muestreo *= 2

        val leida = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = muestreo })
        } ?: throw IllegalArgumentException("No se puede leer la imagen")

        val escala = escala(leida.width, leida.height)
        return if (escala < 1f) {
            Bitmap.createScaledBitmap(leida, (leida.width * escala).toInt(), (leida.height * escala).toInt(), true)
        } else {
            leida
        }
    }
}
