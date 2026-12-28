package hr.smartbudget.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import hr.smartbudget.app.BrziUnosActivity
import hr.smartbudget.app.R
import hr.smartbudget.app.data.TipTransakcije

/** Otvara samo sheet za unos zadanog tipa, bez otvaranja aplikacije. */
internal fun brziUnosIntent(context: Context, tip: TipTransakcije): PendingIntent = PendingIntent.getActivity(
    context,
    1 + tip.ordinal,
    Intent(context, BrziUnosActivity::class.java)
        .putExtra(BrziUnosActivity.EXTRA_TIP, tip.name)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
)

/** Widget samo s gumbima za brzi unos; ne prikazuje iznose pa ga ne treba osvježavati s podacima. */
abstract class GumbiWidget(private val izgled: Int, private vararg val gumbi: Pair<Int, TipTransakcije>) : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val v = RemoteViews(context.packageName, izgled)
        gumbi.forEach { (id, tip) -> v.setOnClickPendingIntent(id, brziUnosIntent(context, tip)) }
        manager.updateAppWidget(ids, v)
    }
}

/** Widget 2×1: gumbi − i +. */
class BrziUnosWidget : GumbiWidget(
    R.layout.widget_brzi_oba, R.id.brzi_prihod to TipTransakcije.PRIHOD, R.id.brzi_trosak to TipTransakcije.TROSAK,
)

/** Widget 1×1: gumb + za prihod. */
class BrziPrihodWidget : GumbiWidget(R.layout.widget_brzi_prihod, R.id.brzi_prihod to TipTransakcije.PRIHOD)

/** Widget 1×1: gumb − za trošak. */
class BrziTrosakWidget : GumbiWidget(R.layout.widget_brzi_trosak, R.id.brzi_trosak to TipTransakcije.TROSAK)
