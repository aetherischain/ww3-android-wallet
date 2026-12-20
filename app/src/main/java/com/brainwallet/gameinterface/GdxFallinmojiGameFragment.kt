package com.brainwallet.gameinterface

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment

/**
 * Placeholder fragment replacing the external LibGDX Fallinmoji game module.
 */
class GdxFallinmojiGameFragment(
    var onExit: (String, ByteArray?) -> Unit = { _, _ -> },
) : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = View(requireContext())

    override fun onResume() {
        super.onResume()
        onExit("{}", null)
    }

    companion object {
        private const val ARG_LAUNCH_PARAMS = "launch_params"
        fun newInstance(launchParams: String) = GdxFallinmojiGameFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_LAUNCH_PARAMS, launchParams)
            }
        }
    }
}
