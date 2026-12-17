package com.example.mam_jetz.sipeka.camera

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.mam_jetz.databinding.ActivityKameraQrBinding
import com.google.android.material.tabs.TabLayoutMediator

class KameraQrActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKameraQrBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKameraQrBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.viewPager.adapter = KameraTabsAdapter(this)

        val titles = arrayOf("Foto Panen", "QR Code", "Scan QR")
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = titles[position]
        }.attach()
    }
}