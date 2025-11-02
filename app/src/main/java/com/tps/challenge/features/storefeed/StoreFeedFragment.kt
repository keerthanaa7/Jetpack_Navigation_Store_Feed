package com.tps.challenge.features.storefeed

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.tps.challenge.Constants
import com.tps.challenge.R
import com.tps.challenge.StoreFeedUIState
import com.tps.challenge.StoreFeedViewModel
import com.tps.challenge.TCApplication
import com.tps.challenge.ViewModelFactory
import com.tps.challenge.network.model.StoreResponse
import javax.inject.Inject

/**
 * Displays the list of Stores with its title, description and the cover image to the user.
 */
class StoreFeedFragment : Fragment() {
    companion object {
        const val TAG = "StoreFeedFragment"
    }

    @Inject
    lateinit var viewModelFactory: ViewModelFactory<StoreFeedViewModel>

    private val storeViewModel: StoreFeedViewModel by lazy {
        viewModelFactory.get<StoreFeedViewModel>(
            requireActivity()
        )
    }
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var storeFeedAdapter: StoreFeedAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        TCApplication.getAppComponent().inject(this)
        //  storeViewModel = ViewModelProvider(this, viewModelFactory).get(StoreFeedViewModel::class.java)
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_store_feed, container, false)
        swipeRefreshLayout = view.findViewById(R.id.swipe_container)
        // Enable if Swipe-To-Refresh functionality will be needed
        swipeRefreshLayout.isEnabled = true

        storeFeedAdapter = StoreFeedAdapter { storeResponse ->
                val storeid = storeResponse.id
                if(! storeid.isNullOrEmpty()){
                    Log.d("StoreFeedFragment", "store name ${storeResponse.name}")
                    val action = StoreFeedFragmentDirections.fromStoreFeedToStoreDetail(storeResponse.name)
                    findNavController().navigate(action)
                }
        }
        recyclerView = view.findViewById(R.id.stores_view)
        recyclerView.apply {
            setHasFixedSize(true)
            layoutManager = LinearLayoutManager(activity)
            // TODO uncomment the line below whe Adapter is implemented
            adapter = storeFeedAdapter
        }
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        ObserveViewModel()
        swipeRefreshLayout.setOnRefreshListener {
            storeViewModel.getStoreList(Constants.DEFAULT_LATITUDE, Constants.DEFAULT_LONGITUDE)
        }

        if (savedInstanceState == null) {
            storeViewModel.getStoreList(Constants.DEFAULT_LATITUDE, Constants.DEFAULT_LONGITUDE)
        }
    }

    fun ObserveViewModel() {

        storeViewModel.storefeedData.observe(viewLifecycleOwner) { state ->
            when (state) {
                is StoreFeedUIState.Loading -> {
                    swipeRefreshLayout.isRefreshing = true
                }

                is StoreFeedUIState.Success -> {
                    swipeRefreshLayout.isRefreshing = false
                    storeFeedAdapter.updateData(state.storelist)
                }

                is StoreFeedUIState.Error -> {
                    swipeRefreshLayout.isRefreshing = false
                }
            }
        }
    }
}
