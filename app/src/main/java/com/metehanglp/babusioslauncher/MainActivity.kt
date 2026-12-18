package com.metehanglp.babusioslauncher

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import android.text.Editable
import android.text.TextWatcher
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
 private lateinit var root: LinearLayout
 private lateinit var appArea: LinearLayout
 private lateinit var allApps: List<android.content.pm.ResolveInfo>
 private var darkMode = false
 private var wallpaperIndex = 0
 private val wallpapers = arrayOf(
  intArrayOf(Color.rgb(35,105,173),Color.rgb(77,191,205),Color.rgb(119,108,208)),
  intArrayOf(Color.rgb(15,35,72),Color.rgb(71,61,130),Color.rgb(14,125,142)),
  intArrayOf(Color.rgb(242,133,111),Color.rgb(241,183,132),Color.rgb(91,133,184)),
  intArrayOf(Color.rgb(31,120,108),Color.rgb(64,176,175),Color.rgb(31,70,120))
 )
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
 private fun white()=if(darkMode) Color.WHITE else Color.WHITE
 private fun glass(alpha:Int=65)=GradientDrawable().apply {
  cornerRadius=dp(23).toFloat()
  setColor(Color.argb(alpha,255,255,255))
  setStroke(dp(1),Color.argb(75,255,255,255))
 }
 private fun label(value:String,size:Float=13f,bold:Boolean=false)=TextView(this).apply {
  text=value; textSize=size; setTextColor(white()); gravity=Gravity.CENTER
  if(bold) typeface=Typeface.DEFAULT_BOLD
  setShadowLayer(2f,1f,1f,Color.argb(90,0,0,0))
 }
 override fun onCreate(savedInstanceState:Bundle?) {
  super.onCreate(savedInstanceState)
  window.statusBarColor=Color.rgb(31,85,135)
  window.navigationBarColor=Color.rgb(30,70,120)
  allApps=loadApps()
  buildHome()
 }
 private fun loadApps():List<android.content.pm.ResolveInfo> =
  packageManager.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)
   .filter { it.activityInfo.packageName!=packageName }
   .distinctBy { it.activityInfo.packageName }
   .sortedBy { it.loadLabel(packageManager).toString().lowercase() }

 private fun buildHome() {
  root=LinearLayout(this).apply {
   orientation=LinearLayout.VERTICAL
   setPadding(dp(17),dp(10),dp(17),dp(10))
   background=GradientDrawable(GradientDrawable.Orientation.TL_BR,wallpapers[wallpaperIndex])
  }
  setContentView(root)

  // iOS-style top status/clock and compact calendar widget
  val top=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL }
  val left=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER_VERTICAL }
  left.addView(label(SimpleDateFormat("HH:mm",Locale.getDefault()).format(Date()),34f,true),LinearLayout.LayoutParams(-1,dp(43)))
  left.addView(label(SimpleDateFormat("EEEE, d MMMM",Locale.getDefault()).format(Date()),13f))
  top.addView(left,LinearLayout.LayoutParams(0,dp(116),1f))
  val calendarCard=LinearLayout(this).apply {
   orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER; background=glass(95)
   setPadding(dp(10),dp(7),dp(10),dp(7))
  }
  val now=Calendar.getInstance()
  calendarCard.addView(label(SimpleDateFormat("MMMM yyyy",Locale.getDefault()).format(now.time),12f,true))
  val days=GridLayout(this).apply { columnCount=7; rowCount=2 }
  val headers=arrayOf("P","S","Ç","P","C","C","P")
  headers.forEach { days.addView(label(it,9f,true),GridLayout.LayoutParams().apply {
   width=dp(20); height=dp(19)
  }) }
  val day=now.get(Calendar.DAY_OF_MONTH)
  val month=now.get(Calendar.MONTH)
  val first=Calendar.getInstance().apply { set(Calendar.DAY_OF_MONTH,1) }
  val offset=(first.get(Calendar.DAY_OF_WEEK)+5)%7
  val max=now.getActualMaximum(Calendar.DAY_OF_MONTH)
  // Compact 2-week date strip, with today's date highlighted.
  for(i in 0 until 14) {
   val n=i-offset+1
   val cell=label(if(n in 1..max) n.toString() else "",10f,n==day)
   if(n==day) cell.background=GradientDrawable().apply {
    shape=GradientDrawable.OVAL; setColor(Color.rgb(55,135,245))
   }
   days.addView(cell,GridLayout.LayoutParams().apply { width=dp(20); height=dp(21) })
  }
  calendarCard.addView(days)
  top.addView(calendarCard,LinearLayout.LayoutParams(dp(174),dp(112)))
  root.addView(top)
  root.addView(space(12))

  // Weather-style widget panel, opens the phone's weather app if installed.
  val weather=LinearLayout(this).apply {
   orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL
   setPadding(dp(16),dp(9),dp(16),dp(9)); background=glass(82)
   setOnClickListener { openWeather() }
  }
  val weatherIcon=label("☀",36f,true)
  weather.addView(weatherIcon,LinearLayout.LayoutParams(dp(55),dp(55)))
  val weatherInfo=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER_VERTICAL }
  weatherInfo.addView(label("Hava Durumu",16f,true).apply { gravity=Gravity.START })
  weatherInfo.addView(label("Konumuna göre hava durumu",11f).apply { gravity=Gravity.START })
  weather.addView(weatherInfo,LinearLayout.LayoutParams(0,-2,1f))
  weather.addView(label("›",30f))
  root.addView(weather,LinearLayout.LayoutParams(-1,dp(76)))
  root.addView(space(10))

  val section=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL }
  section.addView(label("Uygulamalar",14f,true).apply { gravity=Gravity.START },LinearLayout.LayoutParams(0,-2,1f))
  section.addView(label("Tümünü gör  ›",12f).apply {
   setOnClickListener { showAppLibrary() }
  })
  root.addView(section)
  root.addView(space(4))

  appArea=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
  root.addView(appArea,LinearLayout.LayoutParams(-1,0,1f))
  renderHomeIcons()
  
  val dots=label("●   ○   ○",12f)
  root.addView(dots,LinearLayout.LayoutParams(-1,dp(19)))
  val dock=LinearLayout(this).apply {
   orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER
   background=glass(115); setPadding(dp(7),dp(7),dp(7),dp(7))
  }
  val dockApps=chooseDockApps()
  dockApps.forEach { info -> dock.addView(appIcon(info,true),LinearLayout.LayoutParams(0,dp(61),1f)) }
  if(dockApps.isEmpty()) {
   listOf("Telefon","Mesajlar","Kamera","Ayarlar").forEach { name ->
    dock.addView(label("●\n$name",10f),LinearLayout.LayoutParams(0,dp(61),1f))
   }
  }
  root.addView(dock)
  root.addView(space(4))
  val library=label("⌃   Uygulama Arşivi",11f,true).apply {
   setOnClickListener { showAppLibrary() }
  }
  root.addView(library,LinearLayout.LayoutParams(-1,dp(22)))
 }

 private fun renderHomeIcons() {
  appArea.removeAllViews()
  val visible=allApps.take(12)
  visible.chunked(4).forEach { rowApps ->
   val row=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER }
   rowApps.forEach { info -> row.addView(appIcon(info,false),LinearLayout.LayoutParams(0,dp(88),1f)) }
   repeat(4-rowApps.size) { row.addView(View(this),LinearLayout.LayoutParams(0,dp(88),1f)) }
   appArea.addView(row,LinearLayout.LayoutParams(-1,dp(88)))
  }
  if(visible.isEmpty()) appArea.addView(label("Uygulama bulunamadı"))
 }
 private fun appIcon(info:android.content.pm.ResolveInfo,inDock:Boolean):View {
  val cell=LinearLayout(this).apply {
   orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER
   setPadding(dp(2),dp(3),dp(2),dp(3))
   setOnClickListener {
    try { packageManager.getLaunchIntentForPackage(info.activityInfo.packageName)?.let { startActivity(it) } }
    catch (_:Exception) { }
   }
   setOnLongClickListener {
    AlertDialog.Builder(this@MainActivity)
     .setTitle(info.loadLabel(packageManager).toString())
     .setItems(arrayOf("Aç","Uygulama bilgisi","Kaldır")) { _,which ->
      when(which) {
       0 -> packageManager.getLaunchIntentForPackage(info.activityInfo.packageName)?.let { startActivity(it) }
       1 -> try { startActivity(Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+info.activityInfo.packageName))) } catch (_:Exception) {}
       2 -> try { startActivity(Intent(Intent.ACTION_DELETE,Uri.parse("package:"+info.activityInfo.packageName))) } catch (_:Exception) {}
      }
     }.show()
    true
   }
  }
  val icon=ImageView(this).apply {
   setImageDrawable(info.loadIcon(packageManager)); scaleType=ImageView.ScaleType.FIT_CENTER
  }
  cell.addView(icon,LinearLayout.LayoutParams(if(inDock) dp(48) else dp(54),if(inDock) dp(48) else dp(54)))
  if(!inDock) cell.addView(label(info.loadLabel(packageManager).toString(),10f).apply {
   maxLines=1; ellipsize=android.text.TextUtils.TruncateAt.END
  },LinearLayout.LayoutParams(-1,dp(20)))
  return cell
 }
 private fun chooseDockApps():List<android.content.pm.ResolveInfo> {
  val keys=listOf("dialer","phone","contacts","message","messaging","camera","chrome","browser")
  val selected=keys.mapNotNull { key -> allApps.firstOrNull {
   (it.loadLabel(packageManager).toString()+" "+it.activityInfo.packageName).lowercase().contains(key)
  } }.distinctBy { it.activityInfo.packageName }.take(4)
  return if(selected.size>=3) selected else allApps.take(4)
 }
 private fun showAppLibrary() {
  val dialog=AlertDialog.Builder(this).create()
  val panel=LinearLayout(this).apply {
   orientation=LinearLayout.VERTICAL; setPadding(dp(18),dp(15),dp(18),dp(12))
   setBackgroundColor(Color.rgb(29,38,62))
  }
  panel.addView(label("Uygulama Arşivi",22f,true),LinearLayout.LayoutParams(-1,dp(42)))
  val search=EditText(this).apply {
   hint="Uygulama ara"; setSingleLine(true); textSize=15f
   setTextColor(Color.WHITE); setHintTextColor(Color.LTGRAY)
   background=glass(55); setPadding(dp(14),0,dp(14),0)
  }
  panel.addView(search,LinearLayout.LayoutParams(-1,dp(48)))
  val scroll=ScrollView(this)
  val grid=GridLayout(this).apply { columnCount=4 }
  scroll.addView(grid)
  panel.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
  fun fill(query:String) {
   grid.removeAllViews()
   allApps.filter { it.loadLabel(packageManager).toString().contains(query,true) }.forEach { info ->
    val item=appIcon(info,false)
    grid.addView(item,GridLayout.LayoutParams().apply {
     width=0; height=dp(92); columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f)
    })
   }
  }
  fill("")
  search.addTextChangedListener(object:TextWatcher {
   override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int) {}
   override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int) { fill(s?.toString()?: "") }
   override fun afterTextChanged(s:Editable?) {}
  })
  panel.addView(label("Bir uygulamaya dokunarak aç • Uzun basarak seçenekleri gör",10f))
  dialog.setView(panel)
  dialog.show()
  dialog.window?.setLayout((resources.displayMetrics.widthPixels*0.94).toInt(),(resources.displayMetrics.heightPixels*0.82).toInt())
 }
 private fun showSettings() {
  val items=arrayOf("Duvar kâğıdını değiştir","Açık / koyu görünüm","Uygulama arşivi","Ana ekran ayarları","Varsayılan başlatıcı ayarı")
  AlertDialog.Builder(this).setTitle("Babus iOS Launcher").setItems(items) { _,which ->
   when(which) {
    0 -> { wallpaperIndex=(wallpaperIndex+1)%wallpapers.size; root.background=GradientDrawable(GradientDrawable.Orientation.TL_BR,wallpapers[wallpaperIndex]) }
    1 -> { darkMode=!darkMode; Toast.makeText(this,if(darkMode) "Koyu görünüm seçildi" else "Açık görünüm seçildi",Toast.LENGTH_SHORT).show() }
    2 -> showAppLibrary()
    3 -> Toast.makeText(this,"Uygulamaya uzun basarak uygulama seçeneklerini açabilirsin.",Toast.LENGTH_LONG).show()
    4 -> try { startActivity(Intent(android.provider.Settings.ACTION_HOME_SETTINGS)) } catch (_:Exception) {}
   }
  }.setNegativeButton("Kapat",null).show()
 }
 private fun openWeather() {
  val intent=Intent(Intent.ACTION_MAIN).addCategory("android.intent.category.APP_WEATHER")
  try { startActivity(intent) } catch (_:Exception) {
   Toast.makeText(this,"Telefonunda hava durumu uygulaması bulunamadı.",Toast.LENGTH_SHORT).show()
  }
 }
 private fun space(h:Int)=View(this).apply { layoutParams=LinearLayout.LayoutParams(1,dp(h)) }
 override fun onCreateOptionsMenu(menu:android.view.Menu):Boolean {
  menu.add("Ayarlar").setOnMenuItemClickListener { showSettings(); true }
  return true
 }
 override fun onBackPressed() { showAppLibrary() }
}