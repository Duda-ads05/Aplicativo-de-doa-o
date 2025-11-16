package com.example.appdoacao

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.example.appdoacao.databinding.ActivityEditItemBinding

class EditItemActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditItemBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    private var currentItemId: String? = null // Para saber se estamos editando ou criando

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditItemBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = Firebase.firestore
        auth = Firebase.auth

        // Verifica se recebemos um ID da MainActivity
        currentItemId = intent.getStringExtra("ITEM_ID")

        if (currentItemId == null) {
            // Modo "Criar Novo"
            binding.tvTitle.text = "Adicionar Novo Item"
            binding.btnDelete.visibility = View.GONE // Esconde o botão de deletar
        } else {
            // Modo "Editar/Detalhes"
            binding.tvTitle.text = "Editar Item"
            binding.btnSave.text = "Atualizar"
            binding.btnDelete.visibility = View.VISIBLE // Mostra o botão de deletar
            loadItemData(currentItemId!!)
        }

        // Configura o botão Salvar/Atualizar
        binding.btnSave.setOnClickListener {
            saveItem()
        }

        // Configura o botão Deletar
        binding.btnDelete.setOnClickListener {
            deleteItem()
        }
    }

    // Carrega os dados do item se estivermos no modo de edição
    private fun loadItemData(itemId: String) {
        db.collection("items").document(itemId).get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val item = document.toObject(Item::class.java)
                    if(item != null) {
                        binding.etItemTitle.setText(item.title)
                        binding.etItemDescription.setText(item.description)
                        binding.etItemCategory.setText(item.category)
                    }
                } else {
                    Toast.makeText(this, "Item não encontrado.", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Erro ao carregar item.", Toast.LENGTH_SHORT).show()
                finish()
            }
    }

    // Função para Salvar (Criar ou Atualizar)
    private fun saveItem() {
        val title = binding.etItemTitle.text.toString()
        val description = binding.etItemDescription.text.toString()
        val category = binding.etItemCategory.text.toString()
        val userId = auth.currentUser?.uid

        if (title.isEmpty() || description.isEmpty() || category.isEmpty() || userId == null) {
            Toast.makeText(this, "Preencha todos os campos.", Toast.LENGTH_SHORT).show()
            return
        }

        // Cria o objeto (Map) para salvar
        val itemMap = hashMapOf(
            "title" to title,
            "description" to description,
            "category" to category,
            "userId" to userId
        )

        if (currentItemId == null) {
            // (TELA 4) MODO CRIAR
            db.collection("items")
                .add(itemMap)
                .addOnSuccessListener {
                    Toast.makeText(this, "Item salvo com sucesso!", Toast.LENGTH_SHORT).show()
                    finish() // Volta para a lista
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Erro ao salvar: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        } else {
            // (TELA 5) MODO ATUALIZAR
            db.collection("items").document(currentItemId!!)
                .set(itemMap) // set() sobrescreve; update() atualiza campos específicos
                .addOnSuccessListener {
                    Toast.makeText(this, "Item atualizado com sucesso!", Toast.LENGTH_SHORT).show()
                    finish() // Volta para a lista
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Erro ao atualizar: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    // (TELA 6) Função para Deletar
    private fun deleteItem() {
        if (currentItemId != null) {
            db.collection("items").document(currentItemId!!)
                .delete()
                .addOnSuccessListener {
                    Toast.makeText(this, "Item removido.", Toast.LENGTH_SHORT).show()
                    finish() // Volta para a lista
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Erro ao remover: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
