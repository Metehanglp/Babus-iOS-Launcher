package com.metehanglp.babusioslauncher

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.*
import android.text.Editable
import android.text.TextWatcher
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

class MainActivity : Activity() {
 private lateinit var root: LinearLayout
 private lateinit var pages: LinearLayout
 private lateinit var dots: TextView
 private lateinit var allApps: List<android.content.pm.ResolveInfo>
 private var page = 0
 private var wallpaper = 0
 private val pageSize = 20
 private val backgrounds = arrayOf(
  intArrayOf(Color.rgb(27,75,133),Color.rgb(88,154,190),Color.rgb(145,119,190)),
  intArrayOf(Color.rgb(8,25,55),Color.rgb(46,67,119),Color.rgb(26,130,142)),
  intArrayOf(Color.rgb(229,133,130),Color.rgb(244,190,151),Color.rgb(112,139,190)),
  intArrayOf(Color.rgb(34,112,103),Color.rgb(63,169,164),Color.rgb(29,62,112)),
  intArrayOf(Color.rgb(20,24,42),Color.rgb(65,72,110),Color.rgb(116,91,147))
 )
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
 private fun rounded(color:Int, radius:Int=24, stroke:Int=0)=GradientDrawable().apply {
  cornerRadius=dp(radius).toFloat(); setColor(color)
  if(stroke>0) setStroke(dp(1),Color.argb(stroke,255,255,255))
 }
 private fun glass(alpha:Int=48)=rounded(Color.argb(alpha,255,255,255),25,65)
 private fun text(s:String,size:Float,color:Int=Color.WHITE,bold:Boolean=false)=TextView(this).apply {
  text=s; textSize=size; setTextColor(color); gravity=Gravity.CENTER
  if(bold) typeface=Typeface.DEFAULT_BOLD
  setShadowLayer(2f,1f,1f,Color.argb(65,0,0,0))
 }
 override fun onCreate(savedInstanceState:Bundle?) {
  super.onCreate(savedInstanceState)
  window.statusBarColor=Color.rgb(27,75,133)
  window.navigationBarColor=Color.rgb(20,42,75)
  allApps=loadApps()
  buildHome()
 }
 private fun loadApps():List<android.content.pm.ResolveInfo> =
  packageManager.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)
   .filter { it.activityInfo.packageName!=packageName }
   .distinctBy { it.activityInfo.packageName }
   .sortedBy { it.loadLabel(packageManager).toString().lowercase(Locale.getDefault()) }

 private fun buildHome() {
  root=LinearLayout(this).apply {
   orientation=LinearLayout.VERTICAL
   setPadding(dp(19),dp(10),dp(19),dp(7))
   background=GradientDrawable(GradientDrawable.Orientation.TL_BR,backgrounds[wallpaper])
  }
  setContentView(root)
  val status=LinearLayout(this).apply { gravity=Gravity.CENTER_VERTICAL; orientation=LinearLayout.HORIZONTAL }
  status.addView(text(SimpleDateFormat("HH:mm",Locale.getDefault()).format(Date()),15f,Color.WHITE,true),LinearLayout.LayoutParams(0,dp(25),1f))
  status.getChildAt(0).let { (it as TextView).gravity=Gravity.START or Gravity.CENTER_VERTICAL }
  val statusRight=text("●  ◉  ▰",12f); status.addView(statusRight)
  status.setOnClickListener { showControlCenter() }
  root.addView(status)
  root.addView(space(8))

  val hero=LinearLayout(this).apply {
   orientation=LinearLayout.VERTICAL; background=glass(55); setPadding(dp(17),dp(14),dp(17),dp(14))
  }
  val heroTop=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL }
  val clock=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER_VERTICAL }
  clock.addView(text(SimpleDateFormat("EEEE",Locale("tr","TR")).format(Date()).replaceFirstChar { it.uppercase() },13f).apply { gravity=Gravity.START })
  clock.addView(text(SimpleDateFormat("d MMMM",Locale("tr","TR")).format(Date()),25f,Color.WHITE,true).apply { gravity=Gravity.START })
  heroTop.addView(clock,LinearLayout.LayoutParams(0,dp(65),1f))
  val calendar=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER; background=rounded(Color.argb(48,255,255,255),18); setPadding(dp(13),dp(6),dp(13),dp(6)) }
  calendar.addView(text(SimpleDateFormat("MMM",Locale("tr","TR")).format(Date()).uppercase(),10f,Color.WHITE,true))
  calendar.addView(text(SimpleDateFormat("dd",Locale.getDefault()).format(Date()),29f,Color.WHITE,true))
  heroTop.addView(calendar,LinearLayout.LayoutParams(dp(70),dp(65)))
  hero.addView(heroTop)
  hero.addView(space(8))
  val quick=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL }
  quick.addView(text("☀",25f),LinearLayout.LayoutParams(dp(39),dp(34)))
  quick.addView(text("İyi günler",13f).apply { gravity=Gravity.START },LinearLayout.LayoutParams(0,dp(34),1f))
  quick.addView(text("⌕  Ara",13f).apply {
   background=rounded(Color.argb(45,255,255,255),16); setPadding(dp(12),0,dp(12),0)
   setOnClickListener { showAppLibrary(true) }
  },LinearLayout.LayoutParams(dp(90),dp(34)))
  hero.addView(quick)
  root.addView(hero,LinearLayout.LayoutParams(-1,dp(128)))
  root.addView(space(17))

  val heading=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL }
  heading.addView(text("Uygulamalar",17f,Color.WHITE,true).apply { gravity=Gravity.START },LinearLayout.LayoutParams(0,dp(30),1f))
  heading.addView(text("•••",18f).apply { setOnClickListener { showSettings() } })
  root.addView(heading)
  pages=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
  root.addView(pages,LinearLayout.LayoutParams(-1,0,1f))
  dots=text("",13f)
  root.addView(dots,LinearLayout.LayoutParams(-1,dp(23)))
  val dock=LinearLayout(this).apply {
   orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER
   background=rounded(Color.argb(95,235,245,255),27,80)
   setPadding(dp(7),dp(7),dp(7),dp(7))
  }
  val dockApps=chooseDock()
  dockApps.forEach { dock.addView(appIcon(it,true),LinearLayout.LayoutParams(0,dp(65),1f)) }
  root.addView(dock,LinearLayout.LayoutParams(-1,dp(78)))
  root.addView(text("⌃",14f).apply { setOnClickListener { showAppLibrary() } },LinearLayout.LayoutParams(-1,dp(23)))
  renderPage()
  installGestures()
 }
 private fun renderPage() {
  pages.removeAllViews()
  val start=page*pageSize
  val current=allApps.drop(start).take(pageSize)
  current.chunked(4).forEach { group ->
   val row=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.TOP }
   group.forEach { row.addView(appIcon(it,false),LinearLayout.LayoutParams(0,dp(91),1f)) }
   repeat(4-group.size) { row.addView(View(this),LinearLayout.LayoutParams(0,dp(91),1f)) }
   pages.addView(row,LinearLayout.LayoutParams(-1,dp(91)))
  }
  val count=maxOf(1,(allApps.size+pageSize-1)/pageSize)
  dots.text=(0 until count).joinToString("   ") { if(it==page) "●" else "○" }
 }
 private fun installGestures() {
  var downX=0f; var downY=0f
  root.setOnTouchListener { _,e ->
   when(e.action) {
    MotionEvent.ACTION_DOWN -> { downX=e.x; downY=e.y; true }
    MotionEvent.ACTION_UP -> {
     val dx=e.x-downX; val dy=e.y-downY
     if(abs(dx)>dp(65) && abs(dx)>abs(dy)) {
      val count=maxOf(1,(allApps.size+pageSize-1)/pageSize)
      page=(page+if(dx<0) 1 else -1).coerceIn(0,count-1); renderPage(); true
     } else if(dy>dp(75) && downY<dp(70)) { showControlCenter(); true }
     else false
    }
    else -> true
   }
  }
 }
 private fun appIcon(info:android.content.pm.ResolveInfo,dock:Boolean):View {
  val cell=LinearLayout(this).apply {
   orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER; setPadding(dp(2),dp(3),dp(2),dp(3))
   setOnClickListener { launch(info) }
   setOnLongClickListener { appOptions(info); true }
  }
  val icon=ImageView(this).apply { setImageDrawable(info.loadIcon(packageManager)); scaleType=ImageView.ScaleType.FIT_CENTER }
  cell.addView(icon,LinearLayout.LayoutParams(if(dock) dp(49) else dp(56),if(dock) dp(49) else dp(56)))
  if(!dock) cell.addView(text(info.loadLabel(packageManager).toString(),10f).apply {
   maxLines=1; ellipsize=android.text.TextUtils.TruncateAt.END
  },LinearLayout.LayoutParams(-1,dp(21)))
  return cell
 }
 private fun launch(info:android.content.pm.ResolveInfo) {
  try { packageManager.getLaunchIntentForPackage(info.activityInfo.packageName)?.let { startActivity(it) } } catch(_:Exception) {}
 }
 private fun appOptions(info:android.content.pm.ResolveInfo) {
  AlertDialog.Builder(this).setTitle(info.loadLabel(packageManager).toString())
   .setItems(arrayOf("Aç","Uygulama bilgisi","Kaldır")) { _,i ->
    when(i) {
     0 -> launch(info)
     1 -> try { startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+info.activityInfo.packageName))) } catch(_:Exception) {}
     2 -> try { startActivity(Intent(Intent.ACTION_DELETE,Uri.parse("package:"+info.activityInfo.packageName))) } catch(_:Exception) {}
    }
   }.show()
 }
 private fun chooseDock():List<android.content.pm.ResolveInfo> {
  val words=listOf("phone","dialer","message","messaging","camera","chrome","browser")
  val chosen=words.mapNotNull { word -> allApps.firstOrNull {
   (it.loadLabel(packageManager).toString()+" "+it.activityInfo.packageName).lowercase().contains(word)
  } }.distinctBy { it.activityInfo.packageName }.take(4)
  return if(chosen.size==4) chosen else (chosen+allApps.filter { a -> chosen.none { it.activityInfo.packageName==a.activityInfo.packageName } }).take(4)
 }
 private fun showAppLibrary(focusSearch:Boolean=false) {
  val dialog=Dialog(this)
  val panel=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(17),dp(17),dp(17),dp(12)); background=rounded(Color.rgb(239,242,248),28) }
  panel.addView(text("Uygulama Arşivi",22f,Color.rgb(28,35,53),true),LinearLayout.LayoutParams(-1,dp(45)))
  val search=EditText(this).apply {
   hint="Uygulama ara"; textSize=15f; isSingleLine=true; setTextColor(Color.DKGRAY)
   background=rounded(Color.WHITE,17); setPadding(dp(14),0,dp(14),0)
  }
  panel.addView(search,LinearLayout.LayoutParams(-1,dp(48)))
  panel.addView(space(9))
  val scroll=ScrollView(this)
  val grid=GridLayout(this).apply { columnCount=4 }
  scroll.addView(grid); panel.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
  fun fill(q:String) {
   grid.removeAllViews()
   allApps.filter { it.loadLabel(packageManager).toString().contains(q,true) }.forEach { info ->
    val item=appIcon(info,false)
    grid.addView(item,GridLayout.LayoutParams().apply { width=0; height=dp(91); columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f) })
   }
  }
  fill("")
  search.addTextChangedListener(object:TextWatcher {
   override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int) {}
   override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int) { fill(s?.toString()?: "") }
   override fun afterTextChanged(s:Editable?) {}
  })
  dialog.setContentView(panel)
  dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
  dialog.show()
  dialog.window?.setLayout((resources.displayMetrics.widthPixels*0.94).toInt(),(resources.displayMetrics.heightPixels*0.84).toInt())
  if(focusSearch) { search.requestFocus(); search.post { (getSystemService(INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager).showSoftInput(search,android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT) } }
 }
 private fun showControlCenter() {
  val d=Dialog(this)
  val panel=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; background=rounded(Color.rgb(28,39,62),30); setPadding(dp(18),dp(18),dp(18),dp(18)) }
  panel.addView(text("Denetim Merkezi",21f,Color.WHITE,true).apply { gravity=Gravity.START })
  panel.addView(space(13))
  val grid=GridLayout(this).apply { columnCount=2 }
  fun tile(title:String,sub:String,action:()->Unit) {
   val v=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER_VERTICAL; background=rounded(Color.rgb(54,69,96),20); setPadding(dp(14),dp(12),dp(10),dp(12)); setOnClickListener { action() } }
   v.addView(text(title,16f,Color.WHITE,true).apply { gravity=Gravity.START })
   v.addView(text(sub,11f,Color.LTGRAY).apply { gravity=Gravity.START })
   grid.addView(v,GridLayout.LayoutParams().apply { width=0; height=dp(78); columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f); setMargins(dp(4),dp(4),dp(4),dp(4)) })
  }
  tile("Wi-Fi","Ağ ayarlarını aç") { openSettings(Settings.ACTION_WIFI_SETTINGS) }
  tile("Bluetooth","Bağlantı ayarlarını aç") { openSettings(Settings.ACTION_BLUETOOTH_SETTINGS) }
  tile("Ekran","Parlaklık ayarları") { openSettings(Settings.ACTION_DISPLAY_SETTINGS) }
  tile("Ses","Ses ayarları") { openSettings(Settings.ACTION_SOUND_SETTINGS) }
  panel.addView(grid)
  panel.addView(space(8))
  panel.addView(text("Bu kısayollar Android sistem ayarlarını açar; sistem anahtarlarını doğrudan değiştirmez.",10f,Color.LTGRAY))
  d.setContentView(panel); d.window?.setBackgroundDrawableResource(android.R.color.transparent); d.show()
  d.window?.setLayout((resources.displayMetrics.widthPixels*0.92).toInt(),-2)
 }
 private fun openSettings(action:String) { try { startActivity(Intent(action)) } catch(_:Exception) {} }
 private fun showSettings() {
  val choices=arrayOf("Duvar kâğıdını değiştir","Uygulama Arşivi","Varsayılan ana ekran uygulaması","Android ana ekran ayarları")
  AlertDialog.Builder(this).setTitle("Babus iOS Launcher").setItems(choices) { _,i ->
   when(i) {
    0 -> { wallpaper=(wallpaper+1)%backgrounds.size; root.background=GradientDrawable(GradientDrawable.Orientation.TL_BR,backgrounds[wallpaper]) }
    1 -> showAppLibrary()
    2 -> try { startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) } catch(_:Exception) {}
    3 -> try { startActivity(Intent(Settings.ACTION_SETTINGS)) } catch(_:Exception) {}
   }
  }.setNegativeButton("Kapat",null).show()
 }
 private fun space(h:Int)=View(this).apply { layoutParams=LinearLayout.LayoutParams(1,dp(h)) }
 override fun onBackPressed() { showAppLibrary() }
}