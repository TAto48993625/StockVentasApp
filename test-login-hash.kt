import java.security.MessageDigest

fun main() {
    val password = "admin123"
    val bytes = password.toByteArray()
    val md = MessageDigest.getInstance("SHA-256")
    val digest = md.digest(bytes)
    val hashedPassword = digest.fold("") { str, it -> str + "%02x".format(it) }
    
    println("Password: $password")
    println("Hash: $hashedPassword")
    println()
    println("Expected: 240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9")
    println("Match: ${hashedPassword == "240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9"}")
}

main()
