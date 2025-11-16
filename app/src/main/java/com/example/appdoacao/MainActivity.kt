package com.example.appdoacao

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObjects
import com.google.firebase.ktx.Firebase
import com.example.appdoacao.databinding.ActivityMainBinding


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var itemAdapter: ItemAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Configura a Toolbar
        setSupportActionBar(binding.toolbar)

        // Inicializa Firebase
        auth = Firebase.auth
        db = Firebase.firestore

        // Configura o RecyclerView
        setupRecyclerView()

        // Carrega os itens do Firestore
        loadItems()

        // Configura o FAB
        binding.fabAddItem.setOnClickListener {
            val intent = Intent(this, EditItemActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupRecyclerView() {
        itemAdapter = ItemAdapter(emptyList()) { item ->
            // Ação de clique no item: Abrir a tela de edição
            val intent = Intent(this, EditItemActivity::class.java)
            intent.putExtra("ITEM_ID", item.id) // Passa o ID do item
            startActivity(intent)
        }
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = itemAdapter
        }
    }

    private fun loadItems() {
        // Usamos addSnapshotListener para ouvir mudanças em TEMPO REAL
        db.collection("items")
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.w("MainActivity", "Erro ao carregar itens.", e)
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    // Converte os documentos do Firestore para nossa classe Item
                    val items = snapshots.toObjects<Item>()
                    itemAdapter.updateData(items)
                }
            }
    }

    // ---- Configuração do Menu de Logout ----
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu) // Precisamos criar este menu
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_logout -> {
                auth.signOut()
                val intent = Intent(this, LoginActivity::class.java)
                startActivity(intent)
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
