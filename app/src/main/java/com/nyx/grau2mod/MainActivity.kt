package com.nyx.grau2mod

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.nyx.grau2mod.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.inputPackage.setText("com.insolence.projetograu2")

        binding.btnOverlay.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivity(intent)
                Toast.makeText(this, "Conceda a permissao de overlay e toque de novo", Toast.LENGTH_LONG).show()
            } else {
                startService(Intent(this, OverlayService::class.java))
                Toast.makeText(this, "Overlay ligado", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnInject.setOnClickListener {
            val pkg = binding.inputPackage.text.toString().trim()
            if (pkg.isEmpty()) {
                Toast.makeText(this, "Informe o package do jogo", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            Thread {
                val ok = Injector.inject(this, pkg)
                runOnUiThread {
                    Toast.makeText(this, if (ok) "Injecao disparada" else "Falha na injecao (precisa root)", Toast.LENGTH_LONG).show()
                }
            }.start()
        }
    }
}
