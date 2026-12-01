package com.offsec.nhterm.frontend.session.view.extrakey

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.os.Build
import android.util.AttributeSet
import android.view.*
import android.widget.GridLayout
import android.widget.LinearLayout
import com.offsec.nhterm.R
import com.offsec.nhterm.component.ComponentManager
import com.offsec.nhterm.component.config.NeoPreference
import com.offsec.nhterm.component.config.NeoTermPath
import com.offsec.nhterm.component.extrakey.ExtraKeyComponent
import com.offsec.nhterm.frontend.session.terminal.ToggleImeEvent
import org.greenrobot.eventbus.EventBus
import java.io.File

class ExtraKeysView(context: Context, attrs: AttributeSet) : LinearLayout(context, attrs) {
  companion object {
    private val ESC = ControlButton(IExtraButton.KEY_ESC)
    private val TAB = ControlButton(IExtraButton.KEY_TAB)
    private val PAGE_UP = RepeatableButton(IExtraButton.KEY_PAGE_UP)
    private val PAGE_DOWN = RepeatableButton(IExtraButton.KEY_PAGE_DOWN)
    private val HOME = ControlButton(IExtraButton.KEY_HOME)
    private val END = ControlButton(IExtraButton.KEY_END)
    private val ARROW_UP = ArrowButton(IExtraButton.KEY_ARROW_UP)
    private val ARROW_DOWN = ArrowButton(IExtraButton.KEY_ARROW_DOWN)
    private val ARROW_LEFT = ArrowButton(IExtraButton.KEY_ARROW_LEFT)
    private val ARROW_RIGHT = ArrowButton(IExtraButton.KEY_ARROW_RIGHT)
    private val SLASH = ControlButton(IExtraButton.KEY_SLASH)
    private val ENTER = ControlButton(IExtraButton.KEY_ENTER)
    private val TOGGLE_IME = object : ControlButton(KEY_TOGGLE_IME) {
      override fun onClick(view: View) {
        EventBus.getDefault().post(ToggleImeEvent())
      }
    }

    private val MAX_BUTTONS_PER_LINE = 7
    private val DEFAULT_ALPHA = 0.8f
    private val EXPANDED_ALPHA = 0.5f
    private val USER_KEYS_BUTTON_LINE_START = 2
  }

  private val builtinKeys = mutableListOf<IExtraButton>()
  private val userKeys = mutableListOf<IExtraButton>()

  private val buttonBars: MutableList<LinearLayout> = mutableListOf()
  private var typeface: Typeface? = null

  // Initialize StatedControlButton here
  // For avoid memory and context leak.
  private val CTRL = StatedControlButton(IExtraButton.KEY_CTRL)
  private val ALT = StatedControlButton(IExtraButton.KEY_ALT)
  private val FN = StatedControlButton(IExtraButton.KEY_FN)
  private val SHIFT = StatedControlButton(IExtraButton.KEY_SHIFT)

  private var buttonPanelExpanded = false

  private val EXPAND_BUTTONS = object : ControlButton(IExtraButton.KEY_SHOW_ALL_BUTTONS) {
    override fun onClick(view: View) {
      expandButtonPanel()
    }
  }

  private val extraKeyComponent: ExtraKeyComponent

  private val iswatch: Boolean = context.packageManager.hasSystemFeature(PackageManager.FEATURE_WATCH)

  init {
    alpha = DEFAULT_ALPHA
    gravity = Gravity.TOP
    orientation = VERTICAL
    typeface = Typeface.createFromAsset(context.assets, "eks_font.ttf")
    extraKeyComponent = ComponentManager.getComponent<ExtraKeyComponent>()
    initBuiltinKeys()
    loadDefaultUserKeys()
    updateButtons()
    expandButtonPanel(false)
  }

  override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
    if (keyCode == KeyEvent.KEYCODE_BACK && event?.action == KeyEvent.ACTION_DOWN) {
      if (buttonPanelExpanded) {
        expandButtonPanel()
        return true
      }
      return false
    }
    return super.onKeyDown(keyCode, event)
  }

  fun setTextColor(textColor: Int) {
    IExtraButton.NORMAL_TEXT_COLOR = textColor
    updateButtons()
  }

  fun setTypeface(typeface: Typeface?) {
    this.typeface = typeface
    updateButtons()
  }

  fun readControlButton(): Boolean {
    return CTRL.readState()
  }

  fun readAltButton(): Boolean {
    return ALT.readState()
  }

  fun readFnButton(): Boolean {
    return FN.readState()
  }

  fun readShiftButton(): Boolean {
    return SHIFT.readState()
  }

  fun addUserKey(button: IExtraButton) {
    addKeyButton(userKeys, button)
  }

  fun addBuiltinKey(button: IExtraButton) {
    addKeyButton(builtinKeys, button)
  }

  fun clearUserKeys() {
    userKeys.clear()
  }

  fun loadDefaultUserKeys() {
    clearUserKeys()
    val defaultConfig = extraKeyComponent.loadConfigure(File(NeoTermPath.EKS_DEFAULT_FILE))
    if (defaultConfig != null) {
      userKeys.addAll(defaultConfig.shortcutKeys)
    }
  }

  private var watchMoreKeysExpanded = false

  private fun updateWatchControlRows() {
    val built = builtinKeys.toList()
    val custom = userKeys.toList()

    removeAllViews()
    buttonBars.clear()

    val lower = listOf(built[0], built[11], built[6])

    val middle = listOf(
      built[1], built[2], built[3],
      built[4], built[5]
    )

    val upper = listOf(
      built[7], built[8], built[9], built[10]
    ) + custom.take(1) + listOf(built[12])

    val rows = listOf(lower, middle, upper) +
      custom.drop(1).chunked(5)

    rows.forEachIndexed { index, buttons ->
      val bar = createNewButtonBar()

      buttons.forEach { button ->
        addKeyButton(bar, button)
      }

      bar.visibility =
        if (index < 3 || watchMoreKeysExpanded)
          View.VISIBLE
        else View.GONE

      buttonBars.add(bar)
    }

    updateButtonBars()
  }

  fun updateButtons() {
    if (iswatch && builtinKeys.size == 13) {
      updateWatchControlRows()
      return
    }

    buttonBars.forEach { it.removeAllViews() }

    var targetButtonBarIndex = 0
    builtinKeys.plus(userKeys).forEachIndexed { index, button ->
      addKeyButton(getButtonBarOrNew(targetButtonBarIndex), button)
      targetButtonBarIndex = (index + 1) / MAX_BUTTONS_PER_LINE
    }
    updateButtonBars()
  }

  private fun updateButtonBars() {
    removeAllViews()

    buttonBars.asReversed()
      .forEach { addView(it) }
  }

  private fun expandButtonPanel(forceSetExpanded: Boolean? = null) {
    if (iswatch && builtinKeys.size == 13) {
      watchMoreKeysExpanded =
        forceSetExpanded ?: !watchMoreKeysExpanded

      buttonBars.forEachIndexed { index, bar ->
        bar.visibility =
          if (index < 3 || watchMoreKeysExpanded)
            View.VISIBLE
          else View.GONE
      }

      requestLayout()
      return
    }

    if (buttonBars.size <= 2) {
      return
    }

    buttonPanelExpanded = forceSetExpanded ?: !buttonPanelExpanded
    val visibility = if (buttonPanelExpanded) View.VISIBLE else View.GONE
    alpha = if (buttonPanelExpanded) EXPANDED_ALPHA else DEFAULT_ALPHA

    IntRange(USER_KEYS_BUTTON_LINE_START, buttonBars.size - 1)
      .map { buttonBars[it] }
      .forEach { it.visibility = visibility }
  }

  private fun watchDp(value: Float): Int {
    return (value * resources.displayMetrics.density + 0.5f).toInt()
  }

  override fun onLayout(
    changed: Boolean,
    l: Int, t: Int, r: Int, b: Int
  ) {
    super.onLayout(changed, l, t, r, b)

    if (iswatch && resources.configuration.isScreenRound) {
      post { fitWatchButtonBars() }
    }
  }

  private fun fitWatchButtonBars() {
    if (!isAttachedToWindow) return

    val wm = context.getSystemService(
      Context.WINDOW_SERVICE
    ) as? android.view.WindowManager ?: return

    val display = android.graphics.Point()
    wm.defaultDisplay.getRealSize(display)

    val cx = display.x / 2.0
    val cy = display.y / 2.0
    val radius = minOf(display.x, display.y) / 2.0 - watchDp(8f)

    for (i in 0 until childCount) {
      val bar = getChildAt(i) as? LinearLayout ?: continue

      if (bar.visibility != View.VISIBLE || bar.width <= 0)
        continue

      val location = IntArray(2)
      bar.getLocationOnScreen(location)

      val distance = maxOf(
        kotlin.math.abs(location[1] - cy),
        kotlin.math.abs(location[1] + bar.height - cy)
      )

      val half = kotlin.math.sqrt(
        maxOf(0.0, radius * radius - distance * distance)
      )

      val left = kotlin.math.ceil(
        cx - half - location[0]
      ).toInt().coerceIn(0, bar.width / 2)

      val right = kotlin.math.ceil(
        location[0] + bar.width - cx - half
      ).toInt().coerceIn(0, bar.width / 2)

      if (bar.paddingLeft != left || bar.paddingRight != right) {
        bar.setPadding(left, 0, right, 0)
      }
    }
  }

  private fun createNewButtonBar(): LinearLayout {
    val line = LinearLayout(context)

    val layoutParams =
      if (NeoPreference.isExplicitExtraKeysWeightEnabled())
        LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
      else
        LinearLayout.LayoutParams(
          ViewGroup.LayoutParams.MATCH_PARENT,
          ViewGroup.LayoutParams.WRAP_CONTENT
        )

    layoutParams.setMargins(0, 0, 0, 0)
    line.setPadding(0, 0, 0, 0)
    line.gravity = if (iswatch) Gravity.CENTER else Gravity.START
    line.orientation = LinearLayout.HORIZONTAL
    line.layoutParams = if (iswatch) {
      LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        watchDp(25f)
      )
    } else layoutParams
    return line
  }

  private fun getButtonBarOrNew(position: Int): LinearLayout {
    if (position >= buttonBars.size) {
      for (i in 0..(position - buttonBars.size + 1)) {
        buttonBars.add(createNewButtonBar())
      }
    }
    return buttonBars[position]
  }

  private fun addKeyButton(buttons: MutableList<IExtraButton>?, button: IExtraButton) {
    if (buttons != null && !buttons.contains(button)) {
      buttons.add(button)
    }
  }

  private fun addKeyButton(contentView: LinearLayout, extraButton: IExtraButton) {
    val outerButton = extraButton.makeButton(context, null, android.R.attr.buttonBarButtonStyle)

    val param = GridLayout.LayoutParams()
    param.setGravity(Gravity.CENTER)
    param.width = calculateButtonWidth()
    param.height = context.resources.getDimensionPixelSize(R.dimen.eks_height)
    param.setMargins(0, 0, 0, 0)

    outerButton.layoutParams = if (iswatch) {
      LinearLayout.LayoutParams(0, watchDp(25f), 1f)
    } else param

    if (iswatch) {
      outerButton.minimumWidth = 0
      outerButton.minimumHeight = 0
      outerButton.minWidth = 0
      outerButton.minHeight = 0
      outerButton.gravity = Gravity.CENTER
      outerButton.includeFontPadding = false
      outerButton.setTextSize(
        android.util.TypedValue.COMPLEX_UNIT_SP, 10f
      )
    }
    outerButton.maxLines = 1
    outerButton.typeface = typeface
    outerButton.text = extraButton.displayText
    outerButton.setPadding(0, 0, 0, 0)
    outerButton.setTextColor(IExtraButton.NORMAL_TEXT_COLOR)
    outerButton.isAllCaps = false

    outerButton.setOnClickListener {
      val root = rootView
      extraButton.onClick(root)
    }
    contentView.addView(outerButton)
  }

  private fun initBuiltinKeys() {
    // Second Row
    if (iswatch) {
      addBuiltinKey(PAGE_DOWN)
      addBuiltinKey(HOME)
      addBuiltinKey(ARROW_LEFT)
      addBuiltinKey(ARROW_DOWN)
      addBuiltinKey(ARROW_RIGHT)
      addBuiltinKey(TAB)
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        addBuiltinKey(EXPAND_BUTTONS)
      } else {
        addBuiltinKey(SLASH)
      }
    } else {
      addBuiltinKey(CTRL)
      addBuiltinKey(TAB)
      addBuiltinKey(ARROW_LEFT)
      addBuiltinKey(ARROW_DOWN)
      addBuiltinKey(ARROW_RIGHT)
      addBuiltinKey(TOGGLE_IME)
    }

    // First Row
    if (iswatch) {
      addBuiltinKey(PAGE_UP)
      addBuiltinKey(ALT)
      addBuiltinKey(ENTER)
      addBuiltinKey(ARROW_UP)
      addBuiltinKey(TOGGLE_IME)
      addBuiltinKey(CTRL)
      return
    } else {
      addBuiltinKey(ESC)
      addBuiltinKey(ALT)
      addBuiltinKey(PAGE_UP)
      addBuiltinKey(HOME)
      addBuiltinKey(ARROW_UP)
      addBuiltinKey(END)
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      addBuiltinKey(EXPAND_BUTTONS)
    } else {
      addBuiltinKey(SLASH)
    }
  }

  private fun calculateButtonWidth(): Int {
    return context.resources.displayMetrics.widthPixels / ExtraKeysView.MAX_BUTTONS_PER_LINE
  }
}
