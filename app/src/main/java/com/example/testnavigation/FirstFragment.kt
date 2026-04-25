package com.example.testnavigation

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

class FirstFragment : Fragment(R.layout.fragment_first) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TextView>(R.id.tvTitle).text = "FirstFragment"

        view.findViewById<Button>(R.id.btnToSecond).setOnClickListener {
            findNavController().navigate(
                R.id.action_firstFragment_to_secondFragment,
                bundleOf("msg" to "不要为明天忧虑")
            )
        }
    }
}
