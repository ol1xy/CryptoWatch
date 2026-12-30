package com.example.mvvmdemo

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer

import androidx.lifecycle.ViewModelProvider


class MainActivity : AppCompatActivity() {

    private lateinit var tvPrice: TextView
    private lateinit var btnTimer: Button
    private val historyItems = mutableListOf<String>()
    private lateinit var historyAdapter: ArrayAdapter<String>

    lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        val provider = ViewModelProvider(this)
        viewModel = provider.get(MainViewModel::class.java)
        // Инструкции в упражнении
        // https://www.innovationcampus.ru/lms/mod/book/view.php?id=918&chapterid=940
        initView()
        observeViewModel()


    }

    fun observeViewModel() {
        viewModel.currentPrice.observe(this) { priceText ->
            tvPrice.text = priceText
        }

        viewModel.history.observe(this) { list ->
            historyItems.clear()
            historyItems.addAll(list)
            historyAdapter.notifyDataSetChanged()
        }

        viewModel.errorMessage.observe(this) { msg ->
            if (msg != null) {
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                viewModel.clearError()
            }
        }

        viewModel.isTimerRunning.observe(this) {running ->
            btnTimer.text = if (running) "Стоп" else getString(R.string.timer_start)
        }

    }

    fun initView() {
        val spCrypto = findViewById<Spinner>(R.id.sp_crypto)
        val spFiat = findViewById<Spinner>(R.id.sp_fiat)
        tvPrice = findViewById<TextView>(R.id.tv_price)
        val btnRefresh = findViewById<Button>(R.id.btn_refresh)
        val lvHistory = findViewById<ListView>(R.id.lv_history)

        val cryptoAdapter = ArrayAdapter.createFromResource(this, R.array.crypto_coins, android.R.layout.simple_spinner_item)
        cryptoAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        val fiatAdapter = ArrayAdapter.createFromResource(this, R.array.fiat_currencies, android.R.layout.simple_spinner_item)
        fiatAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spCrypto.adapter = cryptoAdapter
        spFiat.adapter = fiatAdapter

        historyAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, historyItems)
        lvHistory.adapter = historyAdapter

        btnRefresh.setOnClickListener {
            val crypto = spCrypto.selectedItem.toString()
            val fiat = spFiat.selectedItem.toString()
            viewModel.loadPrice(crypto, fiat)
        }

        val etInterval = findViewById<EditText>(R.id.et_interval)
        btnTimer = findViewById<Button>(R.id.btn_timer)

        btnTimer.setOnClickListener {
            if (viewModel.isTimerRunning.value == true) {
                viewModel.stopTimer()
            } else  {
                val seconds = etInterval.text.toString().toIntOrNull()
                if (seconds == null ||  seconds < 5) {
                    Toast.makeText(this, "Введите интервал от 5 сек", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val crypto = spCrypto.selectedItem.toString()
                val fiat = spFiat.selectedItem.toString()
                viewModel.startTimer(crypto, fiat, seconds)
            }

        }



    }
}