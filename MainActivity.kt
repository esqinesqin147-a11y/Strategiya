package com.game.Strategia

import android.os.*
import android.widget.*
import android.view.*
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.appcompat.app.AppCompatActivity
import java.util.Random

class MainActivity : AppCompatActivity() {

    private var gold = 400
    private var army = 60
    private var enemyArmy = 50
    private val provinceOwners = MutableList(20) { if (it < 10) 0 else 1 } // 20 Provinces
    private val fortLevels = MutableList(20) { 0 } // Fortification levels
    private val toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
    private val random = Random()
    private var isGameOver = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showMainMenu()
    }

    private fun playSound(type: Int) {
        when(type) {
            1 -> toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 150)
            2 -> toneGen.startTone(ToneGenerator.TONE_CDMA_PIP, 250)
            3 -> toneGen.startTone(ToneGenerator.TONE_SUP_ERROR, 400)
        }
    }

    private fun showMainMenu() {
        val menuLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#05080A"))
        }
        val title = TextView(this).apply {
            text = "STRATEGIA\nv1.0.30"
            setTextColor(Color.parseColor("#00FFCC"))
            textSize = 40f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        val startBtn = Button(this).apply { text = "START CAMPAIGN" }
        startBtn.setOnClickListener { playSound(1); startGame() }
        menuLayout.addView(title)
        menuLayout.addView(startBtn)
        setContentView(menuLayout)
    }

    private fun startGame() {
        isGameOver = false
        val mainLayout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        mainLayout.setBackgroundColor(Color.BLACK)

        val infoPanel = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 16f
            setPadding(30, 40, 30, 40)
            setBackgroundColor(Color.parseColor("#1A1A1A"))
            gravity = Gravity.CENTER
        }
        mainLayout.addView(infoPanel)

        val vScroll = ScrollView(this)
        val hScroll = HorizontalScrollView(this)
        val xeriteGrid = GridLayout(this).apply { 
            columnCount = 5 
            setPadding(60, 60, 60, 60)
        }

        val buttons = Array(20) { index ->
            Button(this).apply {
                val p = GridLayout.LayoutParams()
                p.width = 250; p.height = 250
                p.setMargins(15, 15, 15, 15)
                layoutParams = p
                setOnClickListener { onProvinceClick(index) }
            }
        }
        buttons.forEach { xeriteGrid.addView(it) }

        hScroll.addView(xeriteGrid)
        vScroll.addView(hScroll)
        mainLayout.addView(vScroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val bottom = LinearLayout(this).apply { gravity = Gravity.CENTER; setPadding(0, 20, 0, 40) }
        val btnArmy = Button(this).apply { text = "ARMY (100G)" }
        val btnFort = Button(this).apply { text = "BUILD FORT (200G)" }
        bottom.addView(btnArmy); bottom.addView(btnFort)
        mainLayout.addView(bottom)

        setContentView(mainLayout)

        val handler = Handler(Looper.getMainLooper())
        handler.post(object : Runnable {
            override fun run() {
                if (isGameOver) return
                gold += provinceOwners.count { it == 0 } * 3
                enemyArmy += 5
                if (random.nextInt(100) < 5) enemyStrikes() // 5% chance of attack
                updateUI(buttons, infoPanel)
                checkGameStatus()
                handler.postDelayed(this, 1000)
            }
        })

        btnArmy.setOnClickListener { if (gold >= 100) { playSound(1); gold -= 100; army += 20 } }
        btnFort.setOnClickListener { Toast.makeText(this, "Select your province to build!", Toast.LENGTH_SHORT).show() }
    }

    private fun onProvinceClick(i: Int) {
        if (provinceOwners[i] == 1) { // Attack enemy
            if (army > (enemyArmy * 0.8)) {
                playSound(2); provinceOwners[i] = 0; army -= (enemyArmy / 5)
            } else {
                playSound(3); army /= 2
            }
        } else { // Build fort on your province
            if (gold >= 200) {
                playSound(2); gold -= 200; fortLevels[i]++
                Toast.makeText(this, "Fort upgraded to Lvl ${fortLevels[i]}!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateUI(buttons: Array<Button>, info: TextView) {
        for (i in 0..19) {
            val sh = GradientDrawable().apply { cornerRadius = 20f }
            if (provinceOwners[i] == 0) {
                sh.setColor(Color.parseColor("#1A237E"))
                buttons[i].text = "YOU\n🏰${fortLevels[i]}"
            } else {
                sh.setColor(Color.parseColor("#880E4F"))
                buttons[i].text = "ENM"
            }
            buttons[i].background = sh
        }
        info.text = "GOLD: $gold | ARMY: $army | ENEMY: $enemyArmy"
    }

    private fun enemyStrikes() {
        val myProvinces = provinceOwners.indices.filter { provinceOwners[it] == 0 }
        if (myProvinces.isNotEmpty()) {
            val target = myProvinces[random.nextInt(myProvinces.size)]
            val defense = fortLevels[target] * 30 // Each fort level adds defense
            if (enemyArmy > (army + defense)) {
                provinceOwners[target] = 1; fortLevels[target] = 0; playSound(3)
            }
        }
    }

    private fun checkGameStatus() {
        if (provinceOwners.all { it == 0 }) endGame("VICTORY")
        else if (provinceOwners.all { it == 1 } || army <= 0) endGame("LOSE")
    }

    private fun endGame(result: String) {
        isGameOver = true
        val endLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(if (result == "VICTORY") Color.BLUE else Color.RED)
        }
        val txt = TextView(this).apply {
            text = result
            textSize = 60f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }
        val retry = Button(this).apply { text = "PLAY AGAIN" }
        retry.setOnClickListener { showMainMenu() }
        endLayout.addView(txt); endLayout.addView(retry)
        setContentView(endLayout)
    }
}
