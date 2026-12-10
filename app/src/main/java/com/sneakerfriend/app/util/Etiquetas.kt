package com.sneakerfriend.app.util

import android.content.res.ColorStateList
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import com.sneakerfriend.app.R
import com.sneakerfriend.app.data.model.EstadoAcuerdo
import com.sneakerfriend.app.data.model.EstadoPublicacion

/** Colores de una etiqueta de estado: fondo suave y texto oscuro (cambian solos en el tema oscuro). */
data class ColoresEtiqueta(@ColorRes val fondo: Int, @ColorRes val texto: Int)

object Etiquetas {
    val VERDE = ColoresEtiqueta(R.color.chip_verde_fondo, R.color.chip_verde_texto)
    val AZUL = ColoresEtiqueta(R.color.chip_azul_fondo, R.color.chip_azul_texto)
    val AMARILLO = ColoresEtiqueta(R.color.chip_amarillo_fondo, R.color.chip_amarillo_texto)
    val GRIS = ColoresEtiqueta(R.color.chip_gris_fondo, R.color.chip_gris_texto)

    fun de(estado: EstadoPublicacion): ColoresEtiqueta = when (estado) {
        EstadoPublicacion.ACTIVA -> VERDE
        EstadoPublicacion.EMPAREJADA -> AZUL
        EstadoPublicacion.CERRADA -> GRIS
    }

    fun de(estado: EstadoAcuerdo): ColoresEtiqueta = when (estado) {
        EstadoAcuerdo.PENDIENTE -> AMARILLO
        EstadoAcuerdo.ACEPTADO, EstadoAcuerdo.COMPRADO, EstadoAcuerdo.ENTREGADO -> AZUL
        EstadoAcuerdo.FINALIZADO -> VERDE
        EstadoAcuerdo.RECHAZADO, EstadoAcuerdo.CANCELADO -> GRIS
    }
}

/** Pinta una etiqueta con su texto y sus colores. */
fun TextView.pintarEtiqueta(texto: String, colores: ColoresEtiqueta) {
    text = texto
    backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, colores.fondo))
    setTextColor(ContextCompat.getColor(context, colores.texto))
}
