package uz.bakhrom.testmaster.app

import android.app.Application
import uz.bakhrom.testmaster.repository.AppRepository

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        AppRepository.init(this)
    }
}
