package com.darianmd.esportium.main.services

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.darianmd.esportium.databinding.ItemServiceBinding

class ServicesAdapter(
    private val services: List<Service>,
    private val onViewClickListener: (Service) -> Unit
) : RecyclerView.Adapter<ServicesAdapter.ServiceViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ServiceViewHolder {
        val binding = ItemServiceBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ServiceViewHolder(binding)
    }
    override fun onBindViewHolder(holder: ServiceViewHolder, position: Int) {
        val service = services[position]
        holder.bind(service)
    }
    override fun getItemCount(): Int = services.size
    inner class ServiceViewHolder(private val binding: ItemServiceBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(service: Service) {
            binding.tvServiceTitle.text = service.title
            binding.tvServiceLocation.text = service.location
            binding.tvServicePrice.text = service.price
            binding.btnView.setOnClickListener { onViewClickListener(service) }
        }
    }
}
