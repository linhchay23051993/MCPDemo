package com.example.mcpdemo.home

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.core.widget.doAfterTextChanged
import com.example.mcpdemo.R
import com.example.mcpdemo.databinding.ActivityHomeBinding
import com.example.mcpdemo.databinding.ItemHomeActivityBinding
import com.example.mcpdemo.login.LoginActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import java.util.Calendar

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var userProfile: HomeUserProfile
    private lateinit var allActivities: List<HomeActivityItem>

    private var currentFilter: ActivityFilter = ActivityFilter.ALL
    private var currentQuery: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initializeData()
        setupEdgeToEdge()
        renderHeaderAndHero()
        setupSearchListeners()
        setupClickListeners()
        setupBottomNavigation()
        renderFilterChips()
        renderActivities()
    }

    private fun initializeData() {
        val email = intent.getStringExtra(EXTRA_USER_EMAIL).orEmpty()
        val explicitName = intent.getStringExtra(EXTRA_USER_NAME)
        val rememberMe = intent.getBooleanExtra(EXTRA_REMEMBER_ME, true)

        userProfile = HomeDashboardLogic.buildUserProfile(
            explicitName = explicitName,
            email = email,
            rememberMe = rememberMe,
            fallbackName = getString(R.string.home_default_user_name)
        )

        allActivities = listOf(
            HomeActivityItem(
                id = "act-1",
                title = getString(R.string.home_sample_1_title),
                subtitle = getString(R.string.home_sample_1_subtitle),
                timeLabel = getString(R.string.home_sample_1_time),
                status = ActivityStatus.COMPLETED
            ),
            HomeActivityItem(
                id = "act-2",
                title = getString(R.string.home_sample_2_title),
                subtitle = getString(R.string.home_sample_2_subtitle),
                timeLabel = getString(R.string.home_sample_2_time),
                status = ActivityStatus.IN_PROGRESS
            ),
            HomeActivityItem(
                id = "act-3",
                title = getString(R.string.home_sample_3_title),
                subtitle = getString(R.string.home_sample_3_subtitle),
                timeLabel = getString(R.string.home_sample_3_time),
                status = ActivityStatus.COMPLETED
            ),
            HomeActivityItem(
                id = "act-4",
                title = getString(R.string.home_sample_4_title),
                subtitle = getString(R.string.home_sample_4_subtitle),
                timeLabel = getString(R.string.home_sample_4_time),
                status = ActivityStatus.IN_PROGRESS
            )
        )
    }

    private fun setupEdgeToEdge() {
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        insetsController.isAppearanceLightStatusBars = true
        insetsController.isAppearanceLightNavigationBars = true

        val baseContentTop = binding.contentContainer.paddingTop
        val baseContentStart = binding.contentContainer.paddingLeft
        val baseContentEnd = binding.contentContainer.paddingRight
        val baseContentBottom = binding.contentContainer.paddingBottom
        val baseNavBottom = binding.bottomNav.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootContainer) { _, windowInsets ->
            val systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = windowInsets.getInsets(WindowInsetsCompat.Type.ime())
            val imeExtraBottom = (ime.bottom - systemBars.bottom).coerceAtLeast(0)

            binding.contentContainer.updatePadding(
                left = baseContentStart + systemBars.left,
                top = baseContentTop + systemBars.top,
                right = baseContentEnd + systemBars.right,
                bottom = baseContentBottom + imeExtraBottom
            )
            binding.bottomNav.updatePadding(
                left = systemBars.left,
                right = systemBars.right,
                bottom = baseNavBottom + systemBars.bottom
            )
            WindowInsetsCompat.CONSUMED
        }
    }

    private fun renderHeaderAndHero() {
        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val greetingRes = when (HomeDashboardLogic.greetingPeriodForHour(currentHour)) {
            GreetingPeriod.MORNING -> R.string.home_greeting_morning
            GreetingPeriod.AFTERNOON -> R.string.home_greeting_afternoon
            GreetingPeriod.EVENING -> R.string.home_greeting_evening
        }

        binding.tvGreeting.text = getString(greetingRes)
        binding.tvAvatarInitials.text = userProfile.initials
        binding.tvUserName.text = userProfile.displayName
        binding.tvUserEmail.text = userProfile.email.ifEmpty {
            getString(R.string.login_hint_email)
        }

        val rememberStatus = getString(
            if (userProfile.rememberMe) R.string.login_remember_status_yes
            else R.string.login_remember_status_no
        )
        binding.tvRememberBadge.text = getString(R.string.home_remember_badge, rememberStatus)

        val summary = HomeDashboardLogic.calculateSummary(allActivities)
        binding.tvStatTotal.text = summary.totalCount.toString()
        binding.tvStatCompleted.text = summary.completedCount.toString()
        binding.tvStatInProgress.text = summary.inProgressCount.toString()
    }

    private fun setupSearchListeners() {
        binding.etSearch.doAfterTextChanged { editable ->
            currentQuery = editable?.toString().orEmpty()
            binding.btnClearSearch.isVisible = currentQuery.isNotEmpty()
            renderActivities()
        }

        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                hideKeyboard()
                true
            } else {
                false
            }
        }

        binding.btnClearSearch.setOnClickListener {
            binding.etSearch.text?.clear()
            hideKeyboard()
        }
    }

    private fun setupClickListeners() {
        binding.btnNotification.setOnClickListener {
            binding.vNotificationDot.isVisible = false
            showSnackbar(getString(R.string.home_msg_notification))
        }

        binding.btnLogout.setOnClickListener {
            confirmLogout()
        }

        binding.btnActionCreate.setOnClickListener {
            showSnackbar(getString(R.string.home_msg_action_clicked, getString(R.string.home_action_create)))
        }
        binding.btnActionSchedule.setOnClickListener {
            showSnackbar(getString(R.string.home_msg_action_clicked, getString(R.string.home_action_schedule)))
        }
        binding.btnActionReport.setOnClickListener {
            showSnackbar(getString(R.string.home_msg_action_clicked, getString(R.string.home_action_report)))
        }
        binding.btnActionSettings.setOnClickListener {
            showSnackbar(getString(R.string.home_msg_action_clicked, getString(R.string.home_action_settings)))
        }

        binding.chipFilterAll.setOnClickListener { selectFilter(ActivityFilter.ALL) }
        binding.chipFilterCompleted.setOnClickListener { selectFilter(ActivityFilter.COMPLETED) }
        binding.chipFilterInProgress.setOnClickListener { selectFilter(ActivityFilter.IN_PROGRESS) }
    }

    private fun setupBottomNavigation() {
        binding.bottomNav.selectedItemId = R.id.nav_home
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    binding.scrollView.smoothScrollTo(0, 0)
                    true
                }
                R.id.nav_explore -> {
                    showSnackbar(getString(R.string.home_msg_tab_explore))
                    true
                }
                R.id.nav_notifications -> {
                    binding.vNotificationDot.isVisible = false
                    showSnackbar(getString(R.string.home_msg_tab_notifications))
                    true
                }
                R.id.nav_profile -> {
                    showProfileDialog()
                    true
                }
                else -> false
            }
        }
    }

    private fun selectFilter(filter: ActivityFilter) {
        if (currentFilter == filter) return
        currentFilter = filter
        renderFilterChips()
        renderActivities()
    }

    private fun renderFilterChips() {
        applyChipStyle(binding.chipFilterAll, currentFilter == ActivityFilter.ALL)
        applyChipStyle(binding.chipFilterCompleted, currentFilter == ActivityFilter.COMPLETED)
        applyChipStyle(binding.chipFilterInProgress, currentFilter == ActivityFilter.IN_PROGRESS)
    }

    private fun applyChipStyle(chipView: TextView, selected: Boolean) {
        chipView.setBackgroundResource(
            if (selected) R.drawable.bg_home_chip_selected else R.drawable.bg_home_chip_unselected
        )
        chipView.setTextColor(
            ContextCompat.getColor(
                this,
                if (selected) R.color.register_on_primary else R.color.register_on_surface_variant
            )
        )
    }

    private fun renderActivities() {
        val filtered = HomeDashboardLogic.filterActivities(
            items = allActivities,
            query = currentQuery,
            filter = currentFilter
        )

        binding.tvActivityCount.text = getString(R.string.home_activity_count, filtered.size)
        binding.llActivityList.removeAllViews()
        binding.tvEmptyActivities.isVisible = filtered.isEmpty()

        val inflater = LayoutInflater.from(this)
        filtered.forEach { item ->
            val itemBinding = ItemHomeActivityBinding.inflate(inflater, binding.llActivityList, false)
            bindActivityItem(itemBinding, item)
            binding.llActivityList.addView(itemBinding.root)
        }
    }

    private fun bindActivityItem(itemBinding: ItemHomeActivityBinding, item: HomeActivityItem) {
        val isCompleted = item.status == ActivityStatus.COMPLETED
        val statusLabel = getString(
            if (isCompleted) R.string.home_activity_status_completed
            else R.string.home_activity_status_in_progress
        )

        itemBinding.tvActivityTitle.text = item.title
        itemBinding.tvActivityMeta.text = getString(
            R.string.home_activity_meta_format,
            item.subtitle,
            item.timeLabel
        )
        itemBinding.tvStatusPill.text = statusLabel

        itemBinding.flStatusBadge.setBackgroundResource(
            if (isCompleted) R.drawable.bg_home_badge_emerald else R.drawable.bg_home_badge_indigo
        )
        itemBinding.ivStatusIcon.setImageResource(
            if (isCompleted) R.drawable.ic_check_circle else R.drawable.ic_clock
        )
        itemBinding.tvStatusPill.setBackgroundResource(
            if (isCompleted) R.drawable.bg_home_pill_completed else R.drawable.bg_home_pill_progress
        )
        itemBinding.tvStatusPill.setTextColor(
            ContextCompat.getColor(
                this,
                if (isCompleted) R.color.home_success else R.color.register_primary
            )
        )

        itemBinding.root.setOnClickListener {
            showSnackbar(getString(R.string.home_msg_activity_selected, item.title, statusLabel))
        }
    }

    private fun showProfileDialog() {
        val rememberStatus = getString(
            if (userProfile.rememberMe) R.string.login_remember_status_yes
            else R.string.login_remember_status_no
        )
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_profile_title)
            .setMessage(
                getString(
                    R.string.dialog_profile_message,
                    userProfile.displayName,
                    userProfile.email,
                    rememberStatus
                )
            )
            .setNegativeButton(R.string.dialog_close) { _, _ ->
                binding.bottomNav.selectedItemId = R.id.nav_home
            }
            .setPositiveButton(R.string.dialog_logout_confirm) { _, _ ->
                confirmLogout()
            }
            .setOnCancelListener {
                binding.bottomNav.selectedItemId = R.id.nav_home
            }
            .show()
    }

    private fun confirmLogout() {
        hideKeyboard()
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_logout_title)
            .setMessage(getString(R.string.dialog_logout_message, userProfile.email))
            .setNegativeButton(R.string.dialog_cancel) { _, _ ->
                if (binding.bottomNav.selectedItemId == R.id.nav_profile) {
                    binding.bottomNav.selectedItemId = R.id.nav_home
                }
            }
            .setPositiveButton(R.string.dialog_logout_confirm) { _, _ ->
                performLogout()
            }
            .show()
    }

    private fun performLogout() {
        val intent = LoginActivity.createIntent(
            context = this,
            prefilledEmail = if (userProfile.rememberMe) userProfile.email else null,
            fromLogout = true
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }

    private fun showSnackbar(message: String) {
        Snackbar.make(binding.rootContainer, message, Snackbar.LENGTH_SHORT)
            .setAnchorView(binding.bottomNav)
            .show()
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager ?: return
        val token = currentFocus?.windowToken ?: binding.root.windowToken
        imm.hideSoftInputFromWindow(token, 0)
    }

    companion object {
        const val EXTRA_USER_EMAIL = "com.example.mcpdemo.home.EXTRA_USER_EMAIL"
        const val EXTRA_USER_NAME = "com.example.mcpdemo.home.EXTRA_USER_NAME"
        const val EXTRA_REMEMBER_ME = "com.example.mcpdemo.home.EXTRA_REMEMBER_ME"

        fun createIntent(
            context: Context,
            email: String,
            displayName: String? = null,
            rememberMe: Boolean = true
        ): Intent = Intent(context, HomeActivity::class.java).apply {
            putExtra(EXTRA_USER_EMAIL, email.trim())
            if (!displayName.isNullOrBlank()) {
                putExtra(EXTRA_USER_NAME, displayName.trim())
            }
            putExtra(EXTRA_REMEMBER_ME, rememberMe)
        }
    }
}
