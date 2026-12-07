package site.mannysys.sofiaaprende

import android.app.Application
import site.mannysys.sofiaaprende.data.EduApi
import site.mannysys.sofiaaprende.ui.SoundFx
import site.mannysys.sofiaaprende.ui.Updater

class SofiaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        EduApi.init(this)
        SoundFx.init(this)
        Updater.maybeNotify(this)
    }
}
