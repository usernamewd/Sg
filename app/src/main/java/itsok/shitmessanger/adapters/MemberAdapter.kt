package itsok.shitmessanger.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import itsok.shitmessanger.databinding.ItemMemberBinding
import itsok.shitmessanger.models.Member

class MemberAdapter(
    private var members: List<Member>
) : RecyclerView.Adapter<MemberAdapter.MemberViewHolder>() {
    
    inner class MemberViewHolder(
        private val binding: ItemMemberBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(member: Member) {
            binding.displayName.text = member.displayName
            binding.username.text = "@${member.username}"
            binding.avatarText.text = member.getInitials()
            
            // Show online indicator
            binding.onlineIndicator.visibility = if (member.isOnline) {
                View.VISIBLE
            } else {
                View.GONE
            }
            
            // Show admin badge
            binding.adminBadge.visibility = if (member.isAdmin) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MemberViewHolder {
        val binding = ItemMemberBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MemberViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: MemberViewHolder, position: Int) {
        holder.bind(members[position])
    }
    
    override fun getItemCount(): Int = members.size
    
    fun updateMembers(newMembers: List<Member>) {
        members = newMembers
        notifyDataSetChanged()
    }
}
