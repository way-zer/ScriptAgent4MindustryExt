@file:Import("@project/build/classes/kotlin/main", libraryByFile = true, env="ide")

package bootStrap

suspend fun boot() = ScriptManager.transactionV2 {
    enable("kcp/")
    execute().printResult()

    //add 添加需要加载的脚本(前缀判断) exclude 排除脚本(可以作为依赖被加载)
    enable(ScriptRegistry.allScripts())
    exclude("@")
    exclude("bootStrap/")
    exclude("coreLibrary/extApi/")//lazy load
    exclude("scratch")
    exclude("mirai")//Deprecated

    load("mapScript/")
}.printResult()

onEnable {
    if (Config.mainScript != id)
        return@onEnable ScriptManager.disableScript(this, "仅可通过SAMain启用")
    ScriptManager.afterTransaction {
        boot()
    }
}