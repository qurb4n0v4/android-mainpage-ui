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
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.example.domain.usecase.GetPageUseCase
import com.example.presentation.R
import com.example.presentation.ui.adapter.BannerAdapter
import com.example.presentation.ui.adapter.ItemAdapter
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainPageFragment : Fragment() {

    private lateinit var viewModel: MainPageViewModel

    private lateinit var viewPager: ViewPager2
    private lateinit var indicatorLayout: LinearLayout
    private lateinit var recyclerView: RecyclerView
    private lateinit var searchEditText: TextInputEditText
    private lateinit var fab: FloatingActionButton

    private lateinit var bannerAdapter: BannerAdapter
    private lateinit var itemAdapter: ItemAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_main_page, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val factory = MainPageViewModelFactory(GetPageUseCase())
        viewModel = ViewModelProvider(this, factory)[MainPageViewModel::class.java]

        viewPager = view.findViewById(R.id.viewPagerBanner)
        indicatorLayout = view.findViewById(R.id.layoutIndicator)
        recyclerView = view.findViewById(R.id.recyclerItems)
        searchEditText = view.findViewById(R.id.etSearch)
        fab = view.findViewById(R.id.fabStats)

        setupAdapters()
        observeViewModel()
        setupSearch()
        setupFab()
    }

    private fun setupAdapters() {
        bannerAdapter = BannerAdapter()
        viewPager.adapter = bannerAdapter

        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                viewModel.handleEvent(MainPageUiEvent.PageChangedEvent(position))
            }
        })

        itemAdapter = ItemAdapter()
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = itemAdapter
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.state.collectLatest { state ->
                bannerAdapter.submitList(state.pages.map { it.carouselImage })
                if (viewPager.currentItem != state.pageIndex) {
                    viewPager.setCurrentItem(state.pageIndex, true)
                }

                setupIndicator(state.pages.size, state.pageIndex)

                val currentPage = state.pages.getOrNull(state.pageIndex)
                val avatar = currentPage?.avatar
                itemAdapter.submitList(state.filteredItems, avatar)
            }
        }
    }

    private fun setupIndicator(count: Int, selectedIndex: Int) {
        indicatorLayout.removeAllViews()
        for (i in 0 until count) {
            val dot = ImageView(requireContext()).apply {
                val size = 20
                layoutParams = LinearLayout.LayoutParams(size, size).apply {
                    setMargins(6, 0, 6, 0)
                }
                setImageDrawable(
                    ContextCompat.getDrawable(
                        requireContext(),
                        if (i == selectedIndex) R.drawable.indicator_selected else R.drawable.indicator_unselected
                    )
                )
            }
            indicatorLayout.addView(dot)
        }
    }

    private fun setupSearch() {
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.handleEvent(MainPageUiEvent.SearchChangedEvent(s.toString()))
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupFab() {
        fab.setOnClickListener {
            val state = viewModel.state.value
            val currentItems = state.pages.getOrNull(state.pageIndex)?.items.orEmpty()
            showBottomSheet(currentItems)
        }
    }

    private fun showBottomSheet(items: List<String>) {
        val dialog = BottomSheetDialog(requireContext())
        val view = layoutInflater.inflate(R.layout.bottomsheet_stats, null)
        val textContainer = view.findViewById<LinearLayout>(R.id.layoutStats)
        textContainer.removeAllViews()

        val stats = calculateStats(items)

        val title = TextView(requireContext()).apply { text = "Statistics"; textSize = 18f }
        textContainer.addView(title)

        val countView = TextView(requireContext()).apply { text = "Item count: ${stats.itemCount}" }
        textContainer.addView(countView)

        stats.topChars.forEach { (char, count) ->
            val tv = TextView(requireContext()).apply { text = "$char = $count" }
            textContainer.addView(tv)
        }

        dialog.setContentView(view)
        dialog.show()
    }

    private fun calculateStats(items: List<String>): Stats {
        val map = mutableMapOf<Char, Int>()
        items.forEach { text ->
            text.forEach { char ->
                map[char] = (map[char] ?: 0) + 1
            }
        }
        val top3 = map.toList()
            .sortedByDescending { it.second }
            .take(3)
        return Stats(items.size, top3)
    }
}
