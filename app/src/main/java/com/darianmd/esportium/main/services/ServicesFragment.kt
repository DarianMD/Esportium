package com.darianmd.esportium.main.services

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.darianmd.esportium.databinding.FragmentServicesBinding
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class ServicesFragment : Fragment() {

    private var _binding: FragmentServicesBinding? = null
    private val binding get() = _binding!!
    private lateinit var firestore: FirebaseFirestore
    private lateinit var servicesAdapter: ServicesAdapter
    private val serviceList = mutableListOf<Service>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentServicesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        firestore = FirebaseFirestore.getInstance()
        setupRecyclerView()
        binding.fabCreateService.setOnClickListener {
            startActivity(Intent(requireContext(), CreateServiceActivity::class.java))
        }
        fetchAllServices()
    }

    private fun setupRecyclerView() {
        servicesAdapter = ServicesAdapter(serviceList) { service ->
            viewService(service)
        }
        binding.rvServices.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = servicesAdapter
        }
    }

    private fun fetchAllServices() {
        firestore.collection("services")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.w("ServicesFragment", "Error al escuchar los cambios en los servicios.", e)
                    return@addSnapshotListener
                }
                serviceList.clear()
                for (document in snapshots!!) {
                    val service = document.toObject(Service::class.java).copy(id = document.id)
                    serviceList.add(service)
                }
                servicesAdapter.notifyDataSetChanged()
            }
    }

    private fun viewService(service: Service) {
        val intent = Intent(requireContext(), ServiceDetailActivity::class.java)
        intent.putExtra("SERVICE_ID", service.id)
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
