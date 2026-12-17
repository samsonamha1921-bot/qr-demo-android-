package com.example.qrdemo
import android.app.Activity
import android.os.Bundle
import android.graphics.Bitmap
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import android.content.ContentValues
import android.content.Intent
import android.provider.MediaStore
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
class MainActivity : Activity() {
 private var recipient = "Sample Person"
 private var amount = "2.00"
 private var qr: Bitmap? = null
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  home()
 }
 private fun page(title: String): LinearLayout {
  val root = LinearLayout(this).apply {
   orientation = LinearLayout.VERTICAL
   setPadding(24, 20, 24, 20)
   setBackgroundColor(Color.rgb(246,247,249))
  }
  root.addView(TextView(this).apply {
   text = title; textSize = 24f; gravity = Gravity.CENTER
   setTextColor(Color.BLACK); setPadding(0,12,0,18)
  })
  root.addView(TextView(this).apply {
   text = "DEMO ONLY — NOT A REAL PAYMENT"
   textSize = 14f; gravity = Gravity.CENTER
   setTextColor(Color.rgb(120,70,0))
   setBackgroundColor(Color.rgb(255,238,190))
   setPadding(10,12,10,12)
  })
  return root
 }
 private fun btn(root: LinearLayout, label: String, action: () -> Unit) {
  root.addView(Button(this).apply { text=label; setOnClickListener { action() } })
 }
 private fun home() {
  val r=page("QR Demo App")
  btn(r,"Send Money (DEMO)") { recipientPage() }
  btn(r,"About this demo") {
   Toast.makeText(this,"No real money or payment service is used.",Toast.LENGTH_LONG).show()
  }
  setContentView(r)
 }
 private fun recipientPage() {
  val r=page("Send Money — DEMO")
  val name=EditText(this).apply { hint="Demo recipient"; setText("Sample Person") }
  r.addView(name)
  btn(r,"Continue") { recipient=name.text.toString().ifBlank{"Sample Person"}; amountPage() }
  btn(r,"Back") { home() }
  setContentView(r)
 }
 private fun amountPage() {
  val r=page("Enter demo amount")
  val input=EditText(this).apply { hint="Amount in ETB (test only)"; setText("2.00"); inputType=8194 }
  r.addView(input)
  btn(r,"Continue") {
   val v=input.text.toString().toDoubleOrNull()
   if(v==null || v<=0) Toast.makeText(this,"Enter a valid test amount",Toast.LENGTH_SHORT).show()
   else { amount=input.text.toString(); confirmPage() }
  }
  btn(r,"Back") { recipientPage() }
  setContentView(r)
 }
 private fun confirmPage() {
  val r=page("Demo confirmation")
  r.addView(TextView(this).apply {
   text="Simulation only. No PIN is needed. No money will move."
   textSize=18f; setPadding(0,24,0,24)
  })
  btn(r,"Confirm demo only") { resultPage() }
  btn(r,"Cancel") { home() }
  setContentView(r)
 }
 private fun resultPage() {
  val r=page("Demo transaction")
  r.addView(TextView(this).apply {
   text="SIMULATED SUCCESS\\n\\nAmount: $amount ETB\\nRecipient: $recipient\\n\\nNot a real transfer."
   textSize=20f; gravity=Gravity.CENTER; setPadding(0,28,0,28)
  })
  btn(r,"QR Code") { qrPage() }
  btn(r,"Finished") { home() }
  setContentView(r)
 }
 private fun createQr(): Bitmap {
  val data="DEMO ONLY - NOT A PAYMENT | Recipient: $recipient | Amount: $amount ETB"
  val matrix=MultiFormatWriter().encode(data,BarcodeFormat.QR_CODE,600,600)
  val b=Bitmap.createBitmap(600,600,Bitmap.Config.RGB_565)
  for(x in 0 until 600) for(y in 0 until 600)
   b.setPixel(x,y,if(matrix[x,y]) Color.BLACK else Color.WHITE)
  return b
 }
 private fun qrPage() {
  val r=page("QR Code")
  r.addView(TextView(this).apply {
   text="Payment QR Code — DEMO"; textSize=21f
   gravity=Gravity.CENTER; setTextColor(Color.BLACK); setPadding(0,22,0,16)
  })
  qr=createQr()
  r.addView(ImageView(this).apply { setImageBitmap(qr); adjustViewBounds=true; setPadding(20,20,20,20) },
   LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,650))
  btn(r,"Share demo QR") { shareQr() }
  btn(r,"Download demo QR") {
   val u=saveQr()
   Toast.makeText(this,if(u!=null) "Saved in Pictures / QR Demo" else "Save failed",Toast.LENGTH_LONG).show()
  }
  btn(r,"Back") { resultPage() }
  setContentView(r)
 }
 private fun saveQr(): android.net.Uri? {
  val b=qr ?: createQr()
  val values=ContentValues().apply {
   put(MediaStore.Images.Media.DISPLAY_NAME,"qr-demo.png")
   put(MediaStore.Images.Media.MIME_TYPE,"image/png")
   put(MediaStore.Images.Media.RELATIVE_PATH,"Pictures/QR Demo")
  }
  val uri=contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,values)
  if(uri!=null) contentResolver.openOutputStream(uri)?.use {
   b.compress(Bitmap.CompressFormat.PNG,100,it)
  }
  return uri
 }
 private fun shareQr() {
  val uri=saveQr()
  if(uri==null) {
   Toast.makeText(this,"Could not prepare demo QR",Toast.LENGTH_SHORT).show()
   return
  }
  val send=Intent(Intent.ACTION_SEND).apply {
   type="image/png"; putExtra(Intent.EXTRA_STREAM,uri)
   putExtra(Intent.EXTRA_TEXT,"DEMO ONLY — NOT A REAL PAYMENT")
   addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
  }
  startActivity(Intent.createChooser(send,"Share demo QR"))
 }
}
