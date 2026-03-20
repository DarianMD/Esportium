package com.darianmd.esportium.main.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.darianmd.esportium.auth.AuthActivity
import com.darianmd.esportium.databinding.FragmentProfileBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }
    //instanci
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        firebaseAuth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()
        loadUserProfile()

        binding.btnSaveChanges.setOnClickListener {
            saveUserProfile()
        }

        binding.btnLogout.setOnClickListener {
            firebaseAuth.signOut()
            val intent = Intent(requireContext(), AuthActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        }
    }
//Cargar usuario datos
    private fun loadUserProfile() {
        val uid = firebaseAuth.currentUser!!.uid
        val docRef = firestore.collection("users").document(uid)
        docRef.get()
            .addOnSuccessListener { document ->
                if (document != null) {
                    binding.tvName.text = document.getString("name")
                    binding.etEmail.setText(document.getString("email"))
                    binding.etPhone.setText(document.getString("phone"))
                    binding.etAge.setText(document.getString("age"))
                    binding.etDescription.setText(document.getString("description"))
                    binding.etLocation.setText(document.getString("location"))
                    binding.etFavoriteSports.setText(document.getString("favoriteSports"))
                } else {
                    Toast.makeText(requireContext(), "No se encontró", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { exception ->
                Toast.makeText(requireContext(), "Error al cargar: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
    }
    //Guardar datos usuario
    private fun saveUserProfile() {
        val uid = firebaseAuth.currentUser!!.uid
        val userUpdates = mapOf(
            "email" to binding.etEmail.text.toString(),
            "phone" to binding.etPhone.text.toString(),
            "age" to binding.etAge.text.toString(),
            "description" to binding.etDescription.text.toString(),
            "location" to binding.etLocation.text.toString(),
            "favoriteSports" to binding.etFavoriteSports.text.toString()
        )
        firestore.collection("users").document(uid)
            .update(userUpdates)
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "Perfil actualizado", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(requireContext(), "Error al actualizarl: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
