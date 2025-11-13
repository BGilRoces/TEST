package net.uadeAplicaciones1.pokedex.ui // Paquete actualizado

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import net.uadeAplicaciones1.pokedex.data.Pokemon // Importación actualizada
import net.uadeAplicaciones1.pokedex.databinding.ActivityMainBinding
import net.uadeAplicaciones1.pokedex.databinding.ItemPokemonBinding
import net.uadeAplicaciones1.pokedex.viewmodel.PokedexViewModel // Importación actualizada
import net.uadeAplicaciones1.pokedex.viewmodel.UiState // Importación actualizada
import com.squareup.picasso.Picasso
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    // Inicialización del ViewModel usando el delegado de KTX
    private val viewModel: PokedexViewModel by viewModels()
    private val pokemonAdapter = PokemonAdapter()

    override fun onCreate(bundle: Bundle?) {
        super.onCreate(bundle)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        observeUiState()

        // Listener para recargar cuando el usuario toca el mensaje de error
        binding.textMessage.setOnClickListener {
            // Verificar si el mensaje actual es un error antes de recargar
            if (binding.textMessage.visibility == View.VISIBLE && binding.progressBar.visibility == View.GONE) {
                viewModel.loadPokemon()
            }
        }
    }

    private fun setupRecyclerView() {
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = pokemonAdapter
        }
    }

    // Método CRÍTICO: Observar el LiveData del ViewModel
    private fun observeUiState() {
        viewModel.uiState.observe(this /* Propietario del Ciclo de Vida */) { uiState ->
            // Cuando el estado cambia, actualizamos la UI de forma segura
            when (uiState) {
                is UiState.Loading -> showLoading()
                is UiState.Success -> showSuccess(uiState.pokemonList)
                is UiState.Error -> showError(uiState.message)
            }
        }
    }

    private fun showLoading() {
        binding.progressBar.visibility = View.VISIBLE
        binding.recyclerView.visibility = View.GONE
        binding.textMessage.visibility = View.GONE
    }

    private fun showSuccess(pokemonList: List<Pokemon>) {
        binding.progressBar.visibility = View.GONE
        binding.recyclerView.visibility = View.VISIBLE
        binding.textMessage.visibility = View.GONE
        pokemonAdapter.submitList(pokemonList)
    }

    private fun showError(message: String) {
        binding.progressBar.visibility = View.GONE
        binding.recyclerView.visibility = View.GONE
        binding.textMessage.visibility = View.VISIBLE
        // Indicamos al usuario que puede reintentar
        binding.textMessage.text = "ERROR: $message. Toca para reintentar."
    }
}

// Adaptador para el RecyclerView
class PokemonAdapter : ListAdapter<Pokemon, PokemonAdapter.PokemonViewHolder>(PokemonDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PokemonViewHolder {
        val binding = ItemPokemonBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PokemonViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PokemonViewHolder, position: Int) {
        val pokemon = getItem(position)
        holder.bind(pokemon)
    }

    class PokemonViewHolder(private val binding: ItemPokemonBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(pokemon: Pokemon) {
            // Mostrar ID con formato
            binding.textpokemonid.text = "#${String.format("%03d", pokemon.getPokemonId())}"

            // Capitalizar la primera letra del nombre
            binding.textpokemonname.text = pokemon.name.replaceFirstChar {
                if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
            }

            // Usar Picasso para cargar la imagen (necesitas los drawables ic_pokeball_placeholder y ic_error)
            Picasso.get()
                .load(pokemon.getImageUrl())
                // .placeholder(R.drawable.ic_pokeball_placeholder) // Asegúrate de tener este drawable
                // .error(R.drawable.ic_error) // Asegúrate de tener este drawable
                .into(binding.imagepokemon)

            // Listener de clic
            binding.root.setOnClickListener {
                // Aquí se implementaría la navegación a la pantalla de detalle del Pokémon
            }
        }
    }
}

// Clase para optimizar las actualizaciones del RecyclerView
class PokemonDiffCallback : DiffUtil.ItemCallback<Pokemon>() {
    override fun areItemsTheSame(oldItem: Pokemon, newItem: Pokemon): Boolean {
        return oldItem.name == newItem.name
    }

    override fun areContentsTheSame(oldItem: Pokemon, newItem: Pokemon): Boolean {
        return oldItem == newItem
    }
}