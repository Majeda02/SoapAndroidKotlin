package ma.projet.soapclient.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import ma.projet.soapclient.R
import ma.projet.soapclient.beans.Compte
import java.text.SimpleDateFormat
import java.util.Locale

class CompteAdapter : RecyclerView.Adapter<CompteAdapter.CompteViewHolder>() {

    private val comptes = mutableListOf<Compte>()
    var onDeleteClick: ((Compte) -> Unit)? = null

    fun updateComptes(newComptes: List<Compte>) {
        comptes.clear()
        comptes.addAll(newComptes)
        notifyDataSetChanged()
    }

    fun removeCompte(compte: Compte) {
        val position = comptes.indexOfFirst { it.id == compte.id }
        if (position >= 0) {
            comptes.removeAt(position)
            notifyItemRemoved(position)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CompteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item, parent, false)
        return CompteViewHolder(view)
    }

    override fun getItemCount() = comptes.size

    override fun onBindViewHolder(holder: CompteViewHolder, position: Int) {
        holder.bind(comptes[position])
    }

    inner class CompteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val id: TextView = view.findViewById(R.id.textId)
        private val solde: TextView = view.findViewById(R.id.textSolde)
        private val type: Chip = view.findViewById(R.id.textType)
        private val date: TextView = view.findViewById(R.id.textDate)
        private val btnDelete: MaterialButton = view.findViewById(R.id.btnDelete)

        fun bind(compte: Compte) {
            id.text = "Compte Numéro ${compte.id ?: "-"}"
            solde.text = "${compte.solde} DH"
            type.text = compte.type.name
            date.text = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(compte.dateCreation)
            btnDelete.setOnClickListener { onDeleteClick?.invoke(compte) }
        }
    }
}
