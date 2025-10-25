import akka.NotUsed
import akka.actor.typed.ActorRef
import akka.actor.typed.ActorSystem
import akka.actor.typed.Behavior
import akka.actor.typed.Props
import akka.actor.typed.javadsl.Behaviors
import java.math.BigDecimal
import students.actors.mainactor
import students.commands.studentaccountactor
import java.util.UUID

object Main {
    fun create(): Behavior<studentaccountactor.studentaccountresponses> = Behaviors.receiveMessage {  msg ->
        when(msg){
            is studentaccountactor.createstudentaccountresponse ->
            println("Response: ${msg.message}")

            is studentaccountactor.updatestudentaccountresponse ->
            println("Update response: ${msg.message}, state: ${msg.accountdetails}")

            is studentaccountactor.getstudentaccountresponse ->
            println("Get account response: ${msg.message}, state: ${msg.studentaccount}")

            else -> println("Unknown response: $msg")
        }
        Behaviors.same()
    }
    @JvmStatic
    fun main(args:Array<String>){
            val system: ActorSystem<studentaccountactor.studentaccountcommand> = ActorSystem.create(mainactor.create(), "Studentsystem")
            val responselistener: ActorRef<studentaccountactor.studentaccountresponses> = system.systemActorOf(create(),"Responselistener",
                Props.empty())
            system.tell(
                studentaccountactor.createstudentaccount(
                    studentid = "student-${System.currentTimeMillis()}",
                    initial_amount = BigDecimal(1000),
                    mainaccountactor = responselistener
                )
            )
        Thread.sleep(2000)
        system.terminate()
        }
}
