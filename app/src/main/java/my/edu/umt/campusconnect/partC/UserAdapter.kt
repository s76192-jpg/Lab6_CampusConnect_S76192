package my.edu.umt.campusconnect.partC

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import my.edu.umt.campusconnect.databinding.ItemUserBinding

class UserAdapter : RecyclerView.Adapter<UserAdapter.VH>() {

    private var items: List<User> = emptyList()

    fun submit(list: List<User>) {
        items = list
        notifyDataSetChanged()
    }

    class VH(val b: ItemUserBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemUserBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val user = items[position]
        holder.b.tvName.text = user.name
        holder.b.tvEmail.text = user.email
    }
}
