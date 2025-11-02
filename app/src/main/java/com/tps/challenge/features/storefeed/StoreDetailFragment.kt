package com.tps.challenge.features.storefeed


import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.NavArgs
import androidx.navigation.fragment.navArgs
import com.tps.challenge.R

class StoreDetailFragment: Fragment() {

    private val navArgs: StoreDetailFragmentArgs by navArgs()
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_store_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val storeIdTextview = view.findViewById<TextView>(R.id.store_name)
        storeIdTextview.text = "Displaying details for store id ${navArgs.storeName}"
    }
}