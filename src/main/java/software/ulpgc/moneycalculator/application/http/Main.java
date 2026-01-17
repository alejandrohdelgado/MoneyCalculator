package software.ulpgc.moneycalculator.application.http;

import io.javalin.Javalin;
import software.ulpgc.moneycalculator.application.swing.WebService;
import software.ulpgc.moneycalculator.architecture.model.Currency;

public class Main {
    public static void main(String[] args) {
        // 1. Iniciamos el servidor Javalin en el puerto 8080
        Javalin app = Javalin.create().start(8080);

        // 2. Cargador que se comunica con la API real de Internet (tu WebService)
        WebService.ExchangeRateLoader webLoader = new WebService.ExchangeRateLoader();

        System.out.println("Servidor API encendido en http://localhost:8080");

        // 3. Definimos la ruta de la petición HTTP
        app.get("/exchange/{from}/{to}", ctx -> {
            String fromCode = ctx.pathParam("from");
            String toCode = ctx.pathParam("to");

            // Llamamos a tu lógica de WebService
            var rate = webLoader.load(new Currency(fromCode, ""), new Currency(toCode, ""));

            // Enviamos la respuesta (el número) al que hizo la petición
            ctx.result(String.valueOf(rate));

            // Log en consola para saber que alguien hizo una petición
            System.out.println("Petición recibida: " + fromCode + " -> " + toCode + " | Valor: " + rate);
        });

        app.get("/exchange/view/{from}/{to}/{amount}", ctx -> {
            // 1. Extraemos los tres parámetros
            String from = ctx.pathParam("from");
            String to = ctx.pathParam("to");

            // Convertimos el texto del amount a un número double
            double amount;
            try {
                amount = Double.parseDouble(ctx.pathParam("amount"));
            } catch (NumberFormatException e) {
                ctx.status(400).result("Error: El valor '" + ctx.pathParam("amount") + "' no es un número válido.");
                return;
            }

            // 2. Obtenemos la tasa (para 1 unidad)
            double rate = webLoader.load(new Currency(from, ""), new Currency(to, ""));

            // 3. Calculamos el total
            double total = amount * rate;

            // 4. Actualizamos el HTML para mostrar la operación completa
            String html = """
        <html>
        <head>
            <style>
                body {
                    margin: 0; padding: 0; display: flex; justify-content: center; align-items: center;
                    height: 100vh; background: linear-gradient(135deg, #0396f1, #84c6d5);
                    font-family: 'Segoe UI', sans-serif; color: white;
                }
                .card {
                    background: rgba(255, 255, 255, 0.2);
                    backdrop-filter: blur(10px);
                    border-radius: 20px; padding: 40px;
                    border: 1px solid rgba(255, 255, 255, 0.3);
                    box-shadow: 0 8px 32px 0 rgba(31, 38, 135, 0.37);
                    text-align: center; width: 350px;
                }
                .amount-text { font-size: 1.2em; opacity: 0.8; margin-bottom: 5px; }
                .result-text { font-size: 3.5em; font-weight: bold; margin: 10px 0; }
                .currency-code { font-size: 1.5em; letter-spacing: 2px; }
                .badge { background: #00fd81; color: #1e1e1e; padding: 5px 15px; border-radius: 50px; font-weight: bold; }
            </style>
        </head>
        <body>
            <div class="card">
                <span class="badge">Currency Converter</span>
                <p class="amount-text">%.2f %s is equal to</p>
                <div class="result-text">%.2f</div>
                <div class="currency-code">%s</div>
            </div>
        </body>
        </html>
        """.formatted(amount, from, total, to);

            ctx.html(html);
            System.out.println("Petición recibida: " + from + " -> " + to + " | Valor: " + total);

        });
    }
}
