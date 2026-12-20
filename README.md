# Car Rental Agency (Java RMI)

A distributed client/server application that manages a car rental agency and its garage, built with Java RMI. Course mini-project for Distributed Application Development at ISI (University of Tunis El Manar), 2026-2027.

## What it does

Clients rent and return cars, and report breakdowns by dropping a car at the garage. Mechanics recover the car from the garage and repair it. The server holds the shared state (cars and garage) and enforces the rules:

- a car can only be rented if it is available, by one client at a time
- only the client who rented a car can return it or drop it at the garage
- the garage holds at most one car
- each operation is reserved for its role (client or mechanic)

An impossible operation is refused immediately with an exception, with no waiting.

## Project structure

```
src/
  common/   remote interfaces, Voiture (serializable), Etat, business exceptions
  server/   ServiceAgenceImpl (remote object), Garage, AgenceServer
  client/   ClientApp, MecanoApp, Menu, TestConcurrence
```

## Requirements

Java 8 or later (JDK).

## Build and run

Windows (PowerShell), from the project root:

```
javac --release 8 -encoding UTF-8 -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName
```

Linux / macOS:

```
javac -d bin $(find src -name "*.java")
```

Then start the server first, and each client in its own terminal:

```
java -cp bin server.AgenceServer
java -cp bin client.ClientApp
java -cp bin client.MecanoApp
```

The server starts the RMI registry on port 1099. The client programs accept an optional host name as an argument (default: `localhost`).

Built-in data for testing:

| Role | Identifiers |
|---|---|
| Clients | `C1`, `C2`, `C3` |
| Mechanics | `M1`, `M2` |
| Cars | `101TUN` (Clio), `102TUN` (Golf), `103TUN` (Picanto) |

## How it works

- `ServiceClient` and `ServiceMecanicien` are the remote interfaces for each role. Both extend `ServiceConsultation`, so one lookup is enough to browse and act.
- A single remote object, `ServiceAgenceImpl`, implements both interfaces and is registered under two names.
- `Voiture` is serializable, so clients receive copies, never the server's objects.
- RMI runs each remote call in its own thread. To process requests one at a time, every remote method is `synchronized` on the single server object, so they all share one lock.
- Roles are checked on the server in every method, since any program can call any remote method.

## Concurrency test

```
java -cp bin client.TestConcurrence
```

Two threads act as two clients and send requests at the same moment: both try to rent the same car, then both drop a broken car at the empty garage. In each case one request succeeds and the other is refused immediately. Which one wins can change between runs.

## Limitations

- State is kept in memory and is lost when the server stops.
- The optional multithreaded server (garage coordination with `wait` / `notify`) is not implemented.
