package com.metehanglp.babusioslauncher

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import android.text.Editable
import android.text.TextWatcher

class MainActivity : Activity() {
 private lateinit var root: LinearLayout
 private lateinit var appGrid: GridLayout
 private lateinit var search: EditText
 private var allApps: List<android.content.pm.ResolveInfo> = emptyList()
 private val bgColors = intArrayOf(Color.rgb(14,25,57), Color.rgb(68,49,112), Color.rgb(12,105,128))
 private fun dp(v:Int) = (v * resources.displayMetrics.density).toInt()
 private fun panel() = GradientDrawable().apply {
  cornerRadius=dp(27).toFloat(); setColor(Color.argb(75,255,255,255))
  setStroke(dp(1),Color.argb(75,255,255,255))
 }
 override fun onCreate(savedInstanceState:Bundle?) {
  super.onCreate(savedInstanceState)
  window.statusBarColor=Color.rgb(18,25,52); window.navigationBarColor=Color.rgb(18,25,52)
  allApps=packageManager.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)
   .sortedBy { it.loadLabel(packageManager).toString().lowercase() }
  buildHome()
 }
 private fun buildHome() {
  root=LinearLayout(this).apply {
   orientation=LinearLayout.VERTICAL; setPadding(dp(18),dp(24),dp(18),dp(14))
   background=GradientDrawable(GradientDrawable.Orientation.TL_BR,bgColors)
  }
  setContentView(root)
  val top=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL }
  val heading=TextView(this).apply {
   text="Merhaba ☀\nBabus iOS Launcher"; setTextColor(Color.WHITE); textSize=22f
   typeface=Typeface.DEFAULT_BOLD
  }
  top.addView(heading,LinearLayout.LayoutParams(0,-2,1f))
  val settings=TextView(this).apply {
   text="⚙"; textSize=27f; gravity=Gravity.CENTER; background=panel(); setTextColor(Color.WHITE)
   setOnClickListener { showSettings() }
  }
  top.addView(settings,LinearLayout.LayoutParams(dp(52),dp(52))); root.addView(top)
  root.addView(space(18))
  val widget=TextView(this).apply {
   text="☁  Liquid Glass\n\nAna ekranın hazır. Uygulamalarına dokunarak açabilirsin."
   textSize=16f; setTextColor(Color.WHITE); setPadding(dp(20),dp(18),dp(20),dp(18)); background=panel()
  }
  root.addView(widget,LinearLayout.LayoutParams(-1,dp(132))); root.addView(space(18))
  search=EditText(this).apply {
   hint="⌕  Uygulama ara"; textSize=16f; setTextColor(Color.WHITE)
   setHintTextColor(Color.argb(190,255,255,255)); setSingleLine(true)
   setPadding(dp(18),0,dp(18),0); background=panel()
  }
  root.addView(search,LinearLayout.LayoutParams(-1,dp(52))); root.addView(space(12))
  root.addView(TextView(this).apply {
   text="Uygulamalar"; setTextColor(Color.WHITE); textSize=18f; typeface=Typeface.DEFAULT_BOLD
  })
  root.addView(space(8))
  val scroll=ScrollView(this)
  appGrid=GridLayout(this).apply { columnCount=4; useDefaultMargins=false }
  scroll.addView(appGrid); root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
  renderApps(allApps)
  search.addTextChangedListener(object:TextWatcher {
   override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int) {}
   override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int) {
    renderApps(allApps.filter { it.loadLabel(packageManager).toString().contains(s.toString(),true) })
   }
   override fun afterTextChanged(s:Editable?) {}
  })
  val dock=LinearLayout(this).apply {
   gravity=Gravity.CENTER; orientation=LinearLayout.HORIZONTAL; setPadding(dp(8),dp(10),dp(8),dp(10)); background=panel()
  }
  listOf("☎","✉","🌐","⚙").forEachIndexed { i,symbol ->
   val item=TextView(this).apply {
    text=symbol; textSize=25f; gravity=Gravity.CENTER; setTextColor(Color.WHITE)
    setOnClickListener {
     when(i) {
      0 -> openAction(Intent.ACTION_DIAL)
      1 -> openAction(Intent.ACTION_MAIN,"android.intent.category.APP_EMAIL")
      2 -> openAction(Intent.ACTION_VIEW,data=Uri.parse("https://www.google.com"))
      else -> showSettings()
     }
    }
   }
   dock.addView(item,LinearLayout.LayoutParams(0,dp(54),1f))
  }
  root.addView(space(10)); root.addView(dock)
 }
 private fun renderApps(apps:List<android.content.pm.ResolveInfo>) {
  appGrid.removeAllViews()
  apps.forEach { info ->
   val cell=LinearLayout(this).apply {
    orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER; setPadding(dp(3),dp(8),dp(3),dp(8))
    setOnClickListener {
     try { packageManager.getLaunchIntentForPackage(info.activityInfo.packageName)?.let { startActivity(it) } }
     catch (_:Exception) {}
    }
   }
   val icon=ImageView(this).apply { setImageDrawable(info.loadIcon(packageManager)); scaleType=ImageView.ScaleType.FIT_CENTER }
   cell.addView(icon,LinearLayout.LayoutParams(dp(52),dp(52)))
   val name=TextView(this).apply {
    text=info.loadLabel(packageManager).toString(); setTextColor(Color.WHITE); textSize=10.5f
    gravity=Gravity.CENTER; maxLines=2; ellipsize=android.text.TextUtils.TruncateAt.END
   }
   cell.addView(name,LinearLayout.LayoutParams(-1,dp(32)))
   appGrid.addView(cell,GridLayout.LayoutParams().apply {
    width=0; height=dp(92); columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f)
   })
  }
 }
 private fun showSettings() {
  val choices=arrayOf("Duvar kâğıdı seç","Uygulama bilgisi","Varsayılan başlatıcı ayarı")
  android.app.AlertDialog.Builder(this).setTitle("Babus iOS Launcher").setItems(choices) { _,which ->
   when(which) {
    0 -> try { startActivity(Intent(Intent.ACTION_SET_WALLPAPER)) } catch (_:Exception) {}
    1 -> startActivity(Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:$packageName")))
    2 -> try { startActivity(Intent(android.provider.Settings.ACTION_HOME_SETTINGS)) } catch (_:Exception) {}
   }
  }.setNegativeButton("Kapat",null).show()
 }
 private fun openAction(action:String,category:String?=null,data:Uri?=null) {
  try {
   val intent=Intent(action); if(category!=null) intent.addCategory(category); if(data!=null) intent.data=data
   startActivity(intent)
  } catch (_:Exception) { Toast.makeText(this,"Bu uygulama bulunamadı",Toast.LENGTH_SHORT).show() }
 }
 private fun space(height:Int)=View(this).apply { layoutParams=LinearLayout.LayoutParams(1,dp(height)) }
}
