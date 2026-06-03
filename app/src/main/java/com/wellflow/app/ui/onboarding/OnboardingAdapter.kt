package com.wellflow.app.ui.onboarding

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.wellflow.app.databinding.ItemOnboardingBinding

/**
 * ViewPager2 adapter for modern onboarding pages
 */
class OnboardingAdapter(
    private val pages: List<OnboardingPage>
) : RecyclerView.Adapter<OnboardingAdapter.OnboardingViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OnboardingViewHolder {
        val binding = ItemOnboardingBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return OnboardingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OnboardingViewHolder, position: Int) {
        holder.bind(pages[position])
    }

    override fun getItemCount(): Int = pages.size

    /**
     * ViewHolder for modern onboarding page
     */
    class OnboardingViewHolder(
        private val binding: ItemOnboardingBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(page: OnboardingPage) {
            // Set title and description
            binding.tvTitle.text = page.title
            binding.tvDescription.text = page.description
            
            // Apply modern styling and image based on page type
            when (page.type) {
                OnboardingPageType.WELCOME -> {
                    binding.tvTitle.setTextColor(binding.root.context.getColor(com.wellflow.app.R.color.primary))
                    // Set welcome page image
                    binding.cardIllustration.findViewById<View>(com.wellflow.app.R.id.iconContainer)?.background = 
                        binding.root.context.getDrawable(com.wellflow.app.R.drawable.onboarding1_art)
                }
                OnboardingPageType.GETTING_STARTED -> {
                    binding.tvTitle.setTextColor(binding.root.context.getColor(com.wellflow.app.R.color.text_primary))
                    // Set getting started page image
                    binding.cardIllustration.findViewById<View>(com.wellflow.app.R.id.iconContainer)?.background = 
                        binding.root.context.getDrawable(com.wellflow.app.R.drawable.onboarding2_art)
                }
                else -> {
                    binding.tvTitle.setTextColor(binding.root.context.getColor(com.wellflow.app.R.color.text_primary))
                    // Default image
                    binding.cardIllustration.findViewById<View>(com.wellflow.app.R.id.iconContainer)?.background = 
                        binding.root.context.getDrawable(com.wellflow.app.R.drawable.onboarding1_art)
                }
            }
        }
    }
}

