package com.example.attendancecalculatorapp

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

import com.example.attendancecalculatorapp.databinding.ActivityMainBinding
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import androidx.core.content.ContextCompat


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val allowedSteps = listOf(50, 55, 60, 65, 70, 75, 80, 85, 90, 95, 100)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ View Binding Inflate
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Default SeekBar value
        binding.seekTarget.progress = 75
        binding.tvTargetValue.text = "75%"



        // SeekBar Listener
        binding.seekTarget.setOnSeekBarChangeListener(object :
            android.widget.SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: android.widget.SeekBar?, progress: Int, fromUser: Boolean)
            {
                if (fromUser) {  // ✅ singular, correct spelling
                    val allowedSteps = listOf(50, 55, 60, 65, 70, 75, 80, 85, 90, 95, 100)
                    val nearest = allowedSteps.minByOrNull { kotlin.math.abs(it - progress) } ?: 75
                    seekBar?.progress = nearest
                    binding.tvTargetValue.text = "$nearest%"
                    updateResult()
                }
            }

            override fun onStartTrackingTouch(seekBar: android.widget.SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: android.widget.SeekBar?) {}
        })

        // TextWatcher for live updates
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                updateResult()
            }
        }

        binding.etPresent.addTextChangedListener(watcher)
        binding.etTotal.addTextChangedListener(watcher)


        // Show Button Click
        binding.btnShow.setOnClickListener {
            val presentText = binding.etPresent.text.toString()
            val totalText = binding.etTotal.text.toString()

            if (presentText.isEmpty() || totalText.isEmpty()){
                Toast.makeText(this, "Please Fill both Present and Total Lectures", Toast.LENGTH_SHORT).show()
                binding.tvResultBox.text =""
                binding.bigbox.setBackgroundColor(ContextCompat.getColor(this,android.R.color.white))
                return@setOnClickListener
            }

            val present = presentText.toIntOrNull() ?: 0
            val total = totalText.toIntOrNull() ?: 0


            if (present > total){
                Toast.makeText(this, "Attended Lectures is not more then Total Lectures Done", Toast.LENGTH_SHORT).show()
                binding.tvResultBox.text = ""
                binding.bigbox.setBackgroundColor(ContextCompat.getColor(this, android.R.color.white))
                return@setOnClickListener
            }

            val target = binding.seekTarget.progress / 100.0
            val result = computeResult(present, total, target)
            binding.tvResultBox.text = result
            binding.tvResultBox.visibility = android.view.View.VISIBLE
        }
    }

    private fun updateResult(){
        val presentText = binding.etPresent.text.toString()
        val totalText = binding.etTotal.text.toString()

        if (presentText.isEmpty() && totalText.isEmpty()) {
            binding.tvResultBox.text = ""
            binding.bigbox.setBackgroundColor(ContextCompat.getColor(this, android.R.color.white))
            return

            val present = presentText.toIntOrNull() ?: 0
            val total = totalText.toIntOrNull() ?: 0
            val target = binding.seekTarget.progress / 100.0

            if (present > total) {
                binding.tvResultBox.text = ""
                binding.bigbox.setBackgroundColor(ContextCompat.getColor(this, android.R.color.white))
                return
            }

            val result = computeResult(present, total, target)
            binding.tvResultBox.text = result
            binding.tvResultBox.visibility = android.view.View.VISIBLE
        }
    }



    private fun computeResult(present: Int, total: Int, target: Double): String {
        if (target <= 0.0) return "Select a valid attendance target."
        if (target >= 1.0) return "Target must be less than 100% for this calculator."
        if (total <= 0) return "No lectures done yet. Attend 1 lecture to have 100%."

        val current = present.toDouble() / total.toDouble()
        val sb = StringBuilder()
        sb.append(String.format("Current Attendance: %.2f%% \n", current * 100.0, present, total))

        if (current >= target) {
            val maxBunk = max(0, floor(present / target - total).toInt())
            sb.append("You can bunk up to $maxBunk upcoming lectures.")
            binding.bigbox.setBackgroundColor( ContextCompat.getColor(this@MainActivity,R.color.boxcolorblue))
        } else {
            val required = ceil((target * total - present) / (1.0 - target)).toInt()
            sb.append("You need to attend at least $required upcoming lectures.")
            binding.bigbox.setBackgroundColor( ContextCompat.getColor(this,R.color.boxcolorred))
        }

        return sb.toString()
    }
}
