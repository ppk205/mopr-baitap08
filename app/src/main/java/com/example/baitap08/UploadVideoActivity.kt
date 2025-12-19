package com.example.baitap08

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID

class UploadVideoActivity : AppCompatActivity() {

    private val pickVideo = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            uploadVideo(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_upload_video)

        val auth = FirebaseAuth.getInstance()
        val user = auth.currentUser
        if (user == null) {
            Toast.makeText(this, "Bạn cần đăng nhập trước", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val btnPick = findViewById<Button>(R.id.btnPickVideo)
        val progress = findViewById<ProgressBar>(R.id.progressUpload)
        val tvInfo = findViewById<TextView>(R.id.tvUploadInfo)

        btnPick.setOnClickListener {
            // video/* allows picking any local video.
            pickVideo.launch("video/*")
        }

        fun setUiUploading(uploading: Boolean) {
            btnPick.isEnabled = !uploading
            progress.isIndeterminate = uploading
            progress.visibility = if (uploading) ProgressBar.VISIBLE else ProgressBar.GONE
        }

        setUiUploading(false)

        fun setInfo(msg: String) {
            tvInfo.text = msg
        }

        setInfo("Chọn video để upload lên Firebase Storage. User: ${user.email ?: user.uid}")

        // inner function needs access to UI helpers
        fun setProgress(bytes: Long, total: Long) {
            if (total > 0) {
                val pct = (bytes * 100 / total).toInt()
                progress.isIndeterminate = false
                progress.max = 100
                progress.progress = pct
            }
        }

        // store to properties for uploadVideo
        ui = Ui(btnPick, progress, tvInfo, ::setUiUploading, ::setInfo, ::setProgress)
    }

    private data class Ui(
        val btnPick: Button,
        val progress: ProgressBar,
        val tvInfo: TextView,
        val setUploading: (Boolean) -> Unit,
        val setInfo: (String) -> Unit,
        val setProgress: (Long, Long) -> Unit,
    )

    private lateinit var ui: Ui

    private fun uploadVideo(uri: Uri) {
        val user = FirebaseAuth.getInstance().currentUser ?: return

        val storage = FirebaseStorage.getInstance()
        val fileName = "${System.currentTimeMillis()}_${UUID.randomUUID()}.mp4"
        val ref = storage.reference
            .child("users")
            .child(user.uid)
            .child("shorts")
            .child(fileName)

        ui.setUploading(true)
        ui.setInfo("Đang upload...")

        val uploadTask = ref.putFile(uri)
        uploadTask
            .addOnProgressListener { snap ->
                ui.setProgress(snap.bytesTransferred, snap.totalByteCount)
            }
            .addOnSuccessListener {
                ref.downloadUrl
                    .addOnSuccessListener { downloadUri ->
                        ui.setUploading(false)
                        ui.setInfo("Upload thành công!\nPath: ${ref.path}\nURL: $downloadUri")
                    }
                    .addOnFailureListener { e ->
                        ui.setUploading(false)
                        ui.setInfo("Upload xong nhưng lấy URL thất bại")
                        Toast.makeText(this, e.message ?: "Failed to get download url", Toast.LENGTH_LONG).show()
                    }
            }
            .addOnFailureListener { e ->
                ui.setUploading(false)
                ui.setInfo("Upload thất bại")
                Toast.makeText(this, e.message ?: "Upload failed", Toast.LENGTH_LONG).show()
            }
    }
}

