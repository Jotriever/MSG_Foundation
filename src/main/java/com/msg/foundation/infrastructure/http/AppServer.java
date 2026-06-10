package com.msg.foundation.infrastructure.http;

import com.msg.foundation.infrastructure.http.handler.*;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public class AppServer {

    private static final int PORT = 8080;

    public static void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        server.createContext("/", new StaticFileHandler());
        server.createContext("/api/couples", new CoupleHandler());
        server.createContext("/api/mortgages", new MortgageHandler());
        server.createContext("/api/weekly-funds", new WeeklyFundsHandler());
        server.createContext("/api/repayments", new RepaymentHandler());
        server.createContext("/api/investments", new InvestmentHandler());
        server.createContext("/api/operating-expense", new OperatingExpenseHandler());
        server.createContext("/api/system-config", new SystemConfigHandler());

        server.setExecutor(Executors.newFixedThreadPool(4));
        server.start();
        System.out.println("MSG Foundation server started at http://localhost:" + PORT);
    }
}
