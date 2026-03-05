package itsok.shitmessanger.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import itsok.shitmessanger.databinding.ItemUserBinding
import itsok.shitmessanger.models.User

class UserAdapter(
    private var users: List<User>,
    private val onUserClick: (User) -> Unit
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {
    
    inner class UserViewHolder(
        private val binding: ItemUserBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(user: User) {
            binding.displayName.text = user.displayName
            binding.username.text = "@${user.username}"
            binding.avatarText.text = user.getInitials()
            
            if (!user.bio.isNullOrEmpty()) {
                binding.bio.text = user.bio
                binding.bio.visibility = View.VISIBLE
            } else {
                binding.bio.visibility = View.GONE
            }
            
            binding.userItem.setOnClickListener {
                onUserClick(user)
            }
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val binding = ItemUserBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return UserViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        holder.bind(users[position])
    }
    
    override fun getItemCount(): Int = users.size
    
    fun updateUsers(newUsers: List<User>) {
        users = newUsers
        notifyDataSetChanged()
    }
}
