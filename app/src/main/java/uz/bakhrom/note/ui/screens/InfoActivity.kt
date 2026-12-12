package uz.bakhrom.note.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import uz.bakhrom.note.R
import uz.bakhrom.note.databinding.ActivityInfoBinding

class InfoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInfoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInfoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.apply {
            tvVersion.text = getString(R.string.version, packageManager.getPackageInfo(packageName, 0).versionName)
            btnBack.setOnClickListener { finish() }
            btnMyTelegram.setOnClickListener { open("https://t.me/bakhrom_primqulov") }
            btnMyGithub.setOnClickListener { open("https://github.com/bakhromDeveloper") }
            btnGitaTelegram.setOnClickListener { open("https://t.me/gitauz") }
            btnGitaInstagram.setOnClickListener { open("https://www.instagram.com/gita.uzofficial") }
            btnGitaYoutube.setOnClickListener { open("https://www.youtube.com/channel/UCjegZuzSYR4Ew5NDirQk_mg") }
        }
    }

    private fun open(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: ActivityNotFoundException) {
            // No browser or matching app installed: nothing to open.
        }
    }
}
