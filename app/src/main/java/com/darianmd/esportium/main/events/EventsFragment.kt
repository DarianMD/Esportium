package com.darianmd.esportium.main.events

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.darianmd.esportium.databinding.FragmentEventsBinding
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class EventsFragment : Fragment() {

    private var _binding: FragmentEventsBinding? = null
    private val binding get() = _binding!!

    private lateinit var firestore: FirebaseFirestore
    private lateinit var eventsAdapter: EventsAdapter
    private val eventList = mutableListOf<Event>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEventsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        firestore = FirebaseFirestore.getInstance()
        setupRecyclerView()
        binding.fabCreateEvent.setOnClickListener {
            startActivity(Intent(requireContext(), CreateEventActivity::class.java))
        }

        fetchAllEvents()
    }

    private fun setupRecyclerView() {
        eventsAdapter = EventsAdapter(eventList) { event ->
            viewEvent(event)
        }
        binding.rvEvents.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = eventsAdapter
        }
    }

    private fun fetchAllEvents() {
        firestore.collection("events")
            .orderBy("date", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.e("EventsFragment", "Cambios eventos error", e)
                    return@addSnapshotListener
                }

                if (snapshots == null) {
                    Log.w("EventsFragment", "Null snaptshot.")
                    return@addSnapshotListener
                }

                Log.d("EventsFragment", "Se han recibido ${snapshots.size()}")

                eventList.clear()
                for (document in snapshots) {
                    val event = document.toObject(Event::class.java).copy(id = document.id)
                    eventList.add(event)
                    Log.d("EventsFragment", "Evento añadido: ${event.title}")
                }
                eventsAdapter.notifyDataSetChanged()
            }
    }

    private fun viewEvent(event: Event) {
        val intent = Intent(requireContext(), EventDetailActivity::class.java)
        intent.putExtra("EVENT_ID", event.id)
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
