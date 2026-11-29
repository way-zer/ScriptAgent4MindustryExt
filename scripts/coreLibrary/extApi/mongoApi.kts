@file:Import("org.litote.kmongo:kmongo-coroutine:4.8.0", mavenDepends = true)
@file:Import("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.14.1", mavenDepends = true)

import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import org.litote.kmongo.coroutine.CoroutineClient
import org.litote.kmongo.coroutine.CoroutineCollection
import org.litote.kmongo.coroutine.coroutine
import org.litote.kmongo.reactivestreams.KMongo
import org.litote.kmongo.util.KMongoConfiguration
import java.util.logging.Level

val addr by config.key("mongodb://localhost", "mongo地址", "重载生效")
lateinit var client: CoroutineClient
onEnable {
    try {
        withContextClassloader {
            KMongoConfiguration.registerBsonModule(JavaTimeModule())
            client = KMongo.createClient(addr).coroutine
            onDisable { withContext(Dispatchers.IO) { client.close() } }
        }
    } catch (e: Throwable) {
        logger.log(Level.WARNING, "连接Mongo数据库失败: $addr", e)
        return@onEnable ScriptManager.disableScript(this, "连接Mongo数据库失败: $e")
    }
}

val defaultDBName = "DEFAULT"
@Export
fun db(db: String = defaultDBName) = client.getDatabase(db)
@Export
inline fun <reified T : Any> collection(db: String = defaultDBName): CoroutineCollection<T> {
    return db(db).getCollection()
}