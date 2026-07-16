package examen1;

import java.net.http.*;
import java.net.URI;
import java.util.ArrayList;
import java.util.Scanner;
import org.json.*;
import java.util.Iterator;

public class examen1 {

	static Scanner entrada = new Scanner(System.in);

	static ArrayList<Integer> suscriptores = new ArrayList<>();
	static ArrayList<String> streamers = new ArrayList<>();

// ===================== WRAP (solo presentación) =====================

	static String wrapTexto(String texto, int ancho) {
		StringBuilder sb = new StringBuilder();
		String[] palabras = texto.split(" ");
		int lineaActual = 0;
		for (String palabra : palabras) {
			if (lineaActual + palabra.length() > ancho) {
				sb.append("\n      ");
				lineaActual = 6;
			}
			sb.append(palabra).append(" ");
			lineaActual += palabra.length() + 1;
		}
		return sb.toString().trim();
	}

// ===================== API =====================

	static String consultarGroq(ArrayList<JSONObject> historial) throws Exception {

		JSONArray mensajes = new JSONArray();
		for (JSONObject msg : historial) {
			mensajes.put(msg);
		}

		String requestBody = new JSONObject().put("model", "llama-3.3-70b-versatile").put("max_tokens", 1000)
				.put("messages", mensajes).toString();

		HttpClient client = HttpClient.newHttpClient();
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create("https://api.groq.com/openai/v1/chat/completions"))
				.header("Authorization", "Bearer " + System.getenv("GROQ_API_KEY"))
				.header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(requestBody))
				.build();

		HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
		JSONObject json = new JSONObject(response.body());

		if (json.has("error")) {
			return "Error: " + json.getJSONObject("error").getString("message");
		}

		return json.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content");
	}

// ===================== MAIN =====================
	public static void main(String[] args) throws Exception {

		menu();

	}

	public static void menu() throws Exception {

		boolean repetir = true;

		do {

			System.err.println("----MENU----");

			System.out.println("1-Ranking streamers");

			System.out.println("2-Modificar suscriptores");

			System.out.println("3-Ordenar por suscriptores de mayor a menor");

			System.out.println("4-Agregar streamers");

			System.out.println("5-Consultar con el asistente de IA");

			System.out.println("6-Salir");

			int opcion = entrada.nextInt();

			switch (opcion) {

			case 1:
				rankingStreamers();
				break;

			case 2:
				modificarSuscriptores();
				break;

			case 3:
				mayorAMenor();
				break;

			case 4:
				agregarStreamers();
				break;

			case 5:

				ChatIA();
				break;

			case 6:

				repetir = false;

				break;

			default:
				System.err.println(":(");

			}

		} while (repetir);

	}

	public static void rankingStreamers() {

		if (streamers.isEmpty()) {

			System.err.println("No hay nombres cargados...");

		} else {

			System.out.println("--TOPS 3 MEJORES--");

			for (int i = 0; i < streamers.size(); i++) {

				System.out.println(i + 1 + "-" + streamers.get(i));

				if (i == 2) {

					break;

				}

			}

		}

	}

	public static void mayorAMenor() {

		if (streamers.isEmpty()) {

			System.err.println("No hay nombres cargados...");

		} else {

			System.out.println("--RANKING DE SUSCRIPTORES--");

			for (int i = 0; i < streamers.size(); i++) {

				System.out.println(i + 1 + "-" + streamers.get(i) + "-> Suscriptores :" + suscriptores.get(i));

			}

		}

	}

	public static void modificarSuscriptores() {

		if (streamers.isEmpty()) {

			System.out.println("Ningún nombre registrado..");

		} else {

			System.out.println("Que streamer desea buscar???");

			do {
				String nombre = entrada.next();

				for (int i = 0; i < streamers.size(); i++) {

					if (nombre.equalsIgnoreCase(streamers.get(i))) {

						System.out.println("Modifique los " + suscriptores.get(i) + " Suscriptores:");

						int modifSubs = entrada.nextInt();

						suscriptores.set(i, modifSubs);

						break;
					}
				}
				break;
			} while (true);

		}
	}

	public static void ordenarporSuscriptores() {

		for (int i = 1; i < suscriptores.size(); i++) {
			int actual = suscriptores.get(i);
			String actualaux = streamers.get(i);
			int j = i - 1;
			while (j >= 0 && suscriptores.get(j) < actual) {

				suscriptores.set(j + 1, suscriptores.get(j));
				streamers.set(j + 1, streamers.get(j));
				j--;
			}
			suscriptores.set(j + 1, actual);
			streamers.set(j + 1, actualaux);
		}
	}

	public static void agregarStreamers() {

		while (true) {

			System.out.println("Ingrese el nombre del Streamer que desee:");

			String nombreIngresado = entrada.next();

			if (nombreIngresado.equalsIgnoreCase("Salir")) {

				entrada.nextLine();

				break;
			}
			streamers.add(nombreIngresado);
            
			System.out.println("Ingrese su cantidad de suscriptores:");
           
			int seguidores = entrada.nextInt();
			
			do {
            	
			if(seguidores<0) {
				
				System.err.println("No se admiten valores negativos!!!!!");
				
				seguidores = entrada.nextInt();
			}
			else {
				
				break;
				
			}
            }while(true);
			
			
			suscriptores.add(seguidores);

		}

		ordenarporSuscriptores();

	}

	public static void ChatIA() throws Exception {

		StringBuilder datos = new StringBuilder();

		for (int i = 0; i < streamers.size(); i++) {
			datos.append(streamers.get(i)).append(" -> ").append(suscriptores.get(i)).append("\n");
		}
		entrada.nextLine();

		ArrayList<JSONObject> historial = new ArrayList<>();

		historial.add(new JSONObject().put("role", "system").put("content",
				"Te llamas BOTI, solo podes responder usando estos datos -> " + datos));

		System.out.println("=== CHAT CON LA IA ===");
		System.out.println("(escribí 'salir' para terminar)\n");

		while (true) {
			System.out.print("Vos: ");
			String input = entrada.nextLine();

			if (input.equalsIgnoreCase("salir")) {
				System.out.println("IA: ¡Hasta luego!");
				break;
			}

			historial.add(new JSONObject().put("role", "user").put("content", input));

			String respuesta = consultarGroq(historial);
			System.out.println("IA: " + wrapTexto(respuesta, 80) + "\n");

			historial.add(new JSONObject().put("role", "assistant").put("content", respuesta));
		}

	}

}
