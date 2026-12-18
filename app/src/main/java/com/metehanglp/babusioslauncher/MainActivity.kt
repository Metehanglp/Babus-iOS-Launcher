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
import android.text.format.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
 private lateinit var root: LinearLayout
 private lateinit var pages: LinearLayout
 private lateinit var pager: HorizontalScrollView
 private lateinit var dots: TextView
 private lateinit var search: EditText
 private var allApps: List<android.content.pm.ResolveInfo> = emptyList()
 private var pageWidth = 0
 private val bgColors = intArrayOf(Color.rgb(30,48,82), Color.rgb(91,78,126), Color.rgb(24,105,125))
 private fun dp(v:Int) = (v * resources.displayMetrics.density).toInt()
 private fun glass() = GradientDrawable().apply {
  cornerRadius=dp(25).toFloat()
  setColor(Color.argb(65,255,255,255))
  setStroke(dp(1),Color.argb(70,255,255,255))
 }
 override fun onCreate(savedInstanceState:Bundle?) {
  super.onCreate(savedInstanceState)
  window.statusBarColor=Color.rgb(30,48,82)
  window.navigationBarColor=Color.rgb(30,48,82)
  allApps=packageManager.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)
   .distinctBy { it.activityInfo.packageName }
   .sortedBy { it.loadLabel(packageManager).toString().lowercase() }
  buildHome()
 }
 private fun buildHome() {
  root=LinearLayout(this).apply {
   orientation=LinearLayout.VERTICAL
   setPadding(dp(18),dp(18),dp(18),dp(12))
   background=GradientDrawable(GradientDrawable.Orientation.TL_BR,bgColors)
  }
  setContentView(root)

  val top=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL }
  val clock=TextView(this).apply {
   text=SimpleDateFormat("HH:mm",Locale.getDefault()).format(Date())+"\n"+
    SimpleDateFormat("EEEE, d MMMM",Locale.getDefault()).format(Date())
   setTextColor(Color.WHITE); textSize=17f; typeface=Typeface.DEFAULT_BOLD
  }
  top.addView(clock,LinearLayout.LayoutParams(0,-2,1f))
  val settings=TextView(this).apply {
   text="⚙"; textSize=25f; gravity=Gravity.CENTER; setTextColor(Color.WHITE); background=glass()
   setOnClickListener { showSettings() }
  }
  top.addView(settings,LinearLayout.LayoutParams(dp(48),dp(48)))
  root.addView(top)
  root.addView(space(18))

  val widget=LinearLayout(this).apply {
   orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL
   setPadding(dp(16),dp(12),dp(16),dp(12)); background=glass()
  }
  val weather=TextView(this).apply {
   text="☀️"; textSize=35f
  }
  widget.addView(weather)
  val widgetText=TextView(this).apply {
   text="Güzel bir gün olsun!\nBabus iOS Launcher"
   setTextColor(Color.WHITE); textSize=15f; typeface=Typeface.DEFAULT_BOLD
   setPadding(dp(12),0,0,0)
  }
  widget.addView(widgetText)
  root.addView(widget,LinearLayout.LayoutParams(-1,dp(94)))
  root.addView(space(14))

  search=EditText(this).apply {
   hint="⌕  Ara"; textSize=15f; setTextColor(Color.WHITE)
   setHintTextColor(Color.argb(190,255,255,255)); setSingleLine(true)
   setPadding(dp(16),0,dp(16),0); background=glass()
  }
  root.addView(search,LinearLayout.LayoutParams(-1,dp(46)))
  root.addView(space(10))

  pager=HorizontalScrollView(this).apply {
   isHorizontalScrollBarEnabled=false
   overScrollMode=View.OVER_SCROLL_NEVER
   isFillViewport=true
  }
  pages=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL }
  pager.addView(pages)
  root.addView(pager,LinearLayout.LayoutParams(-1,0,1f))
  dots=TextView(this).apply {
   text="●"; textSize=13f; gravity=Gravity.CENTER
   setTextColor(Color.WHITE); setPadding(0,dp(5),0,dp(5))
  }
  root.addView(dots,LinearLayout.LayoutParams(-1,dp(25)))
  pager.viewTreeObserver.addOnScrollChangedListener {
   if(pageWidth>0) {
    val page=(pager.scrollX + pageWidth/2)/pageWidth
    val count=pages.childCount
    dots.text=(0 until count).joinToString("   ") { if(it==page) "●" else "○" }
   }
  }

  val dock=LinearLayout(this).apply {
   gravity=Gravity.CENTER; orientation=LinearLayout.HORIZONTAL
   setPadding(dp(8),dp(8),dp(8),dp(8)); background=glass()
  }
  val dockItems=listOf("☎","✉","🌐","⚙")
  dockItems.forEachIndexed { i,symbol ->
   val item=TextView(this).apply {
    text=symbol; textSize=27f; gravity=Gravity.CENTER; setTextColor(Color.WHITE)
    setOnClickListener {
     when(i) {
      0 -> openAction(Intent.ACTION_DIAL)
      1 -> openAction(Intent.ACTION_MAIN,"android.intent.category.APP_EMAIL")
      2 -> openAction(Intent.ACTION_VIEW,data=Uri.parse("https://www.google.com"))
      else -> showSettings()
     }
    }
   }
   dock.addView(item,LinearLayout.LayoutParams(0,dp(58),1f))
  }
  root.addView(dock)

  search.addTextChangedListener(object:TextWatcher {
   override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int) {}
   override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int) {
    renderPages(if(s.isNullOrBlank()) allApps else allApps.filter {
     it.loadLabel(packageManager).toString().contains(s.toString(),true)
    })
   }
   override fun afterTextChanged(s:Editable?) {}
  })
  root.post {
   pageWidth=root.width
   renderPages(allApps)
  }
 }
 private fun renderPages(apps:List<android.content.pm.ResolveInfo>) {
  if(pageWidth<=0) pageWidth=resources.displayMetrics.widthPixels-dp(36)
  pages.removeAllViews()
  val perPage=20
  val chunks=apps.chunked(perPage).ifEmpty { listOf(emptyList()) }
  chunks.forEachIndexed { pageIndex,chunk ->
   val grid=GridLayout(this).apply { columnCount=4; useDefaultMargins=false }
   chunk.forEach { info ->
    val cell=LinearLayout(this).apply {
     orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER
     setPadding(dp(2),dp(7),dp(2),dp(7))
     setOnClickListener {
      try { packageManager.getLaunchIntentForPackage(info.activityInfo.packageName)?.let { startActivity(it) } }
      catch (_:Exception) {}
     }
     setOnLongClickListener {
      try { startActivity(Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
       Uri.parse("package:"+info.activityInfo.packageName))) } catch (_:Exception) {}
      true
     }
    }
    val icon=ImageView(this).apply {
     setImageDrawable(info.loadIcon(packageManager)); scaleType=ImageView.ScaleType.FIT_CENTER
     background=GradientDrawable().apply { cornerRadius=dp(13).toFloat(); setColor(Color.argb(25,255,255,255)) }
    }
    cell.addView(icon,LinearLayout.LayoutParams(dp(56),dp(56)))
    val name=TextView(this).apply {
     text=info.loadLabel(packageManager).toString(); setTextColor(Color.WHITE)
     textSize=10.5f; gravity=Gravity.CENTER; maxLines=1
     ellipsize=android.text.TextUtils.TruncateAt.END
     setShadowLayer(2f,1f,1f,Color.BLACK)
    }
    cell.addView(name,LinearLayout.LayoutParams(-1,dp(22)))
    grid.addView(cell,GridLayout.LayoutParams().apply {
     width=0; height=dp(91); columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f)
    })
   }
   val page=FrameLayout(this)
   page.addView(grid,FrameLayout.LayoutParams(-1,-2,Gravity.TOP))
   pages.addView(page,LinearLayout.LayoutParams(pageWidth,-1))
  }
  dots.text=(chunks.indices).joinToString("   ") { if(it==0) "●" else "○" }
  pager.post { pager.scrollTo(0,0) }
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