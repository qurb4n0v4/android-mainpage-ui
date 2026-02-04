package com.example.presentation.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.example.domain.usecase.GetPageUseCase
import com.example.presentation.R
import com.example.presentation.databinding.FragmentMainPageBinding
import com.example.presentation.model.Stats
import com.example.presentation.ui.adapter.BannerAdapter
import com.example.presentation.ui.adapter.ItemAdapter
import com.google.android.material.bottomsheet.BottomSheetDialog

class MainPageFragment : Fragment() {

    private var _binding: FragmentMainPageBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: MainPageViewModel
    private lateinit var bannerAdapter: BannerAdapter
    private lateinit var itemAdapter: ItemAdapter

    private var isInitialSetup = true

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMainPageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val factory = MainPageViewModelFactory(GetPageUseCase())
        viewModel = ViewModelProvider(this, factory)[MainPageViewModel::class.java]

        setupAdapters()
        observeViewModel()
        setupSearch()
        setupFab()
    }

    private fun setupAdapters() {
        bannerAdapter = BannerAdapter()
        binding.viewPagerBanner.adapter = bannerAdapter

        binding.viewPagerBanner.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                val actualSize = viewModel.state.value?.pages?.size ?: 0
                if (actualSize > 0) {
                    val actualPosition = position % actualSize
                    viewModel.updatePageIndex(actualPosition)
                }
            }
        })

        itemAdapter = ItemAdapter()
        binding.recyclerItems.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerItems.adapter = itemAdapter
    }

    private fun observeViewModel() {
        viewModel.state.observe(viewLifecycleOwner) { state ->
            bannerAdapter.submitList(state.pages.map { it.carouselImage })

            if (isInitialSetup && state.pages.isNotEmpty()) {
                isInitialSetup = false
                binding.viewPagerBanner.post {
                    val startPosition = Int.MAX_VALUE / 2
                    val alignedPosition = startPosition - (startPosition % state.pages.size)
                    binding.viewPagerBanner.setCurrentItem(alignedPosition, false)
                }
            }

            setupIndicator(state.pages.size, state.pageIndex)

            val avatar = state.pages.getOrNull(state.pageIndex)?.avatar
            itemAdapter.submitList(state.filteredItems, avatar)
        }

        viewModel.event.observe(viewLifecycleOwner) { event ->
            if (event is MainPageUiEffect.ShowBottomSheetEffect) {
                viewModel.stats.value?.let { stats ->
                    showBottomSheet(stats)
                }
            }
        }
    }

    private fun setupIndicator(count: Int, selectedIndex: Int) {
        binding.layoutIndicator.removeAllViews()

        val dotSize = resources.getDimensionPixelSize(R.dimen.spacing_m)
        val dotMargin = resources.getDimensionPixelSize(R.dimen.spacing_s)

        repeat(count) { i ->
            val dot = ImageView(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(dotSize, dotSize).apply {
                    setMargins(dotMargin, 0, dotMargin, 0)
                }
                setImageDrawable(
                    ContextCompat.getDrawable(
                        requireContext(),
                        if (i == selectedIndex)
                            R.drawable.indicator_selected
                        else
                            R.drawable.indicator_unselected
                    )
                )
            }
            binding.layoutIndicator.addView(dot)
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.handleEvent(MainPageUiEvent.SearchChangedEvent(s.toString()))
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupFab() {
        binding.fabStats.setOnClickListener {
            viewModel.handleEvent(MainPageUiEvent.FabClickedEvent)
        }
    }

    private fun showBottomSheet(stats: Stats) {
        val dialog = BottomSheetDialog(requireContext())
        val view = layoutInflater.inflate(R.layout.bottomsheet_stats, null)
        val container = view.findViewById<LinearLayout>(R.id.layoutStats)

        container.removeAllViews()
        container.addView(TextView(requireContext()).apply {
            text = getString(R.string.statistics_title)
        })
        container.addView(TextView(requireContext()).apply {
            text = getString(R.string.stats_item_count, stats.itemCount)
        })
        stats.topChars.forEach { (char, count) ->
            container.addView(TextView(requireContext()).apply { text = "$char = $count" })
        }

        dialog.setContentView(view)
        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
