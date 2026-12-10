package com.sneakerfriend.app.ui.comun

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.sneakerfriend.app.R
import com.sneakerfriend.app.ServiceLocator
import com.sneakerfriend.app.databinding.FragmentProximamenteBinding

/**
 * Pantalla provisional para Inicio, Buscar y Acuerdos.
 * Se sustituirá por las pantallas reales en las partes 2 y 3 de la fase 4.
 */
class ProximamenteFragment : Fragment(R.layout.fragment_proximamente) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentProximamenteBinding.bind(view)

        val nombre = ServiceLocator.sessionManager.nombre ?: ""
        binding.textoSaludo.text = getString(R.string.saludo, nombre)

        val texto = arguments?.getInt("texto") ?: 0
        if (texto != 0) binding.texto.setText(texto)
    }
}
