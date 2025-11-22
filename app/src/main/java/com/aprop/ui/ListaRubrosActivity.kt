package com.aprop.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.aprop.R
import com.aprop.viewmodel.RubrosUiState
import com.aprop.viewmodel.RubrosViewModel
import com.aprop.viewmodel.RubrosViewModelFactory
import kotlinx.coroutines.launch

class ListaRubrosActivity : ComponentActivity() {

    private lateinit var viewModel: RubrosViewModel
    private lateinit var recycler: RecyclerView
    private lateinit var progress: ProgressBar
    private lateinit var empty: TextView
    private lateinit var adapter: RubroAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lista_rubros)

        recycler = findViewById(R.id.recyclerRubros)
        progress = findViewById(R.id.progressRubros)
        empty = findViewById(R.id.emptyView)

        adapter = RubroAdapter { rubro ->
            // Al tocar un rubro, vamos a la pantalla que ya tenemos
            val i = Intent(this, ProfesionalesPorRubroActivity::class.java)
            i.putExtra("rubro_id", rubro.id)
            i.putExtra("rubro_name", rubro.name)
            startActivity(i)
        }

        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        viewModel = ViewModelProvider(this, RubrosViewModelFactory(application))
            .get(RubrosViewModel::class.java)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    when (state) {
                        is RubrosUiState.Loading -> {
                            progress.visibility = View.VISIBLE
                            empty.visibility = View.GONE
                        }
                        is RubrosUiState.Error -> {
                            progress.visibility = View.GONE
                            empty.visibility = View.VISIBLE
                            empty.text = "Error cargando rubros"
                            adapter.submit(emptyList())
                        }
                        is RubrosUiState.Data -> {
                            progress.visibility = View.GONE
                            if (state.rubros.isEmpty()) {
                                empty.visibility = View.VISIBLE
                                adapter.submit(emptyList())
                            } else {
                                empty.visibility = View.GONE
                                adapter.submit(state.rubros)
                            }
                        }
                        RubrosUiState.Idle -> Unit
                    }
                }
            }
        }

        viewModel.loadRubros()
    }
}
