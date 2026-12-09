# t4-ejercicios — Tema 4: Bases de Datos

Esqueleto de los ejercicios del Tema 4 de *Programación Avanzada (22354)*, Grado en Ingeniería
Telemática, UIB-EPS. Los enunciados están en la
[página de ejercicios del tema](https://uib-22354-programacion-avanzada.github.io/website/es/ejercicios/tema4.html);
aquí tienes el código y los ficheros SQL sobre los que trabajar.

Es un proyecto **Maven** para **Java 25** con pruebas en **JUnit 5**, preparado para **GitHub
Codespaces**. El esqueleto **compila desde el primer momento**, pero las pruebas fallan: tu trabajo
consiste en ponerlas en verde.

## Cómo empezar

Sea cual sea la vía, lo primero es lo mismo: pulsa **Use this template** → **Create a new
repository** y créalo en **tu cuenta personal**. A partir de ahí tienes dos caminos, y **los dos
valen igual**: es un proyecto Maven corriente.

**En el navegador, con Codespaces.** No hay nada que instalar. En tu copia, **Code** →
**Codespaces** → **Create codespace on main**. Se abre VS Code con el JDK 25 y Maven ya puestos. En
el terminal:

```bash
java -version    # debe empezar por: openjdk version "25
mvn test         # verás fallos: es lo esperado al empezar
```

> **Recuerda detener el Codespace** cuando termines (**Code → Codespaces → ⋯ → Stop codespace**):
> mientras está encendido consume tu cuota mensual gratuita.

**En tu ordenador, con IntelliJ IDEA o con VS Code.** Clona tu copia y abre el proyecto por su
`pom.xml`: en IntelliJ, **File → Open** y selecciona el `pom.xml` (elige *Open as Project*); en VS
Code, abre la carpeta y deja que la extensión de Java la importe. Necesitas un **JDK 25**; IntelliJ
puede descargarlo él mismo desde *File → Project Structure → SDK*.

**No hay base de datos que instalar.** Como en `t4-ejemplos`, el gestor es **H2**, que entra en el
proyecto como una dependencia Maven más. Cada prueba crea su propia base de datos **en memoria**,
la carga con el script que necesita y la tira al terminar: nada de lo que hagas se queda
estropeado.

## Dos clases de ejercicios

Los diez ejercicios son de dos clases, y se trabajan de forma distinta:

- **Los de SQL** (4.1.x y 4.2.x) se escriben en **ficheros `.sql`**, en
  `src/main/resources/ejercicios`. Cada fichero trae un comentario que dice qué va dentro y sobre
  qué base de datos se ejecuta, y una línea `-- TODO 4.X.k` donde empezar. Las pruebas ejecutan tu
  fichero contra H2 y comprueban el resultado.
- **Los de JDBC** (4.3.x) se escriben en **clases Java**, en
  `src/main/java/es/uib/prgava/tema4/ejercicios`, como en los temas anteriores.

## Un ejercicio, una clase de prueba

Cada ejercicio se comprueba con una clase de prueba, y solo con esa. Para trabajar en uno, abre su
clase de prueba y pulsa el botón de ejecutar que aparece junto al nombre de la clase: el ▶ en VS
Code, la flecha verde del margen izquierdo en IntelliJ.

| Ejercicio | Dónde se escribe | Clase de prueba |
|---|---|---|
| 4.1.1 | `ejercicios/4.1.1-soporte.sql` | `SoporteTest` |
| 4.1.2 | `ejercicios/4.1.2-matriculas.sql`, `ejercicios/4.1.2-plano.sql` | `MatriculasTest` |
| 4.2.1 | `ejercicios/4.2.1-puertos.sql` | `PuertosTest` |
| 4.2.2 | `ejercicios/4.2.2a.sql` a `4.2.2d.sql` | `ConsultasTest` |
| 4.2.3 | `ejercicios/4.2.3a.sql` a `4.2.3d.sql` | `CombinacionesTest` |
| 4.2.4 | `ejercicios/4.2.4-devolver.sql`, `ejercicios/4.2.4-deshacer.sql` | `TransaccionesSqlTest` |
| 4.3.1 | `ConsultasRed` | `ConsultasRedTest` |
| 4.3.2 | `RepositorioSocios` | `RepositorioSociosTest` |
| 4.3.3 | `RegistroMediciones` | `RegistroMedicionesTest` |
| 4.3.4 | `Devoluciones` | `DevolucionesTest` |

**Al clonar, todas estas pruebas fallan. Es lo normal**: son la lista de tareas, no una avería. Un
fichero SQL sin hacer falla con el mensaje *«todavía no tiene ninguna sentencia: está por
hacer»*, y una clase sin hacer, con la `UnsupportedOperationException` de su `TODO`.

En `src/test/java` hay además una clase, `BaseDeDatos`, que no es una prueba: son las utilidades
con las que las pruebas crean las bases de datos y ejecutan tus ficheros. No hace falta leerla.

## Ver lo que sale: `ProbarSQL` y `ConsolaSQL`

Las pruebas dicen si un fichero SQL está bien, pero mientras lo escribes conviene **ver lo que
sale**. Para eso hay dos programas.

**`ProbarSQL`** ejecuta tus ficheros sobre una base de datos nueva y muestra el resultado como la
consola. El primer argumento dice con qué empieza la base de datos, `biblioteca`, `red` o `vacia`,
y los siguientes son los ficheros, que se ejecutan en orden:

```bash
mvn -q compile exec:java -Dexec.mainClass=es.uib.prgava.tema4.ejercicios.ProbarSQL -Dexec.args="biblioteca 4.2.2a.sql"
mvn -q compile exec:java -Dexec.mainClass=es.uib.prgava.tema4.ejercicios.ProbarSQL -Dexec.args="vacia 4.1.2-matriculas.sql 4.1.2-plano.sql"
```

**`ConsolaSQL`** es la misma consola de `t4-ejemplos`: abre H2 sobre la biblioteca o la red, y
ahí se puede probar cualquier sentencia a mano antes de copiarla al fichero.

```bash
mvn -q compile exec:java -Dexec.mainClass=es.uib.prgava.tema4.ConsolaSQL                  # la biblioteca
mvn -q compile exec:java -Dexec.mainClass=es.uib.prgava.tema4.ConsolaSQL -Dexec.args=red  # la red
```

## Cómo está organizado

```text
t4-ejercicios/
├── pom.xml                                       ← proyecto Maven (Java 25, H2, JUnit 5)
└── src/
    ├── main/
    │   ├── java/es/uib/prgava/tema4/
    │   │   ├── ConsolaSQL.java                   ← la consola de H2
    │   │   └── ejercicios/                       ← tus clases de JDBC, ProbarSQL y los records
    │   └── resources/
    │       ├── biblioteca.sql, red.sql           ← los scripts del tema, sin cambios
    │       └── ejercicios/                       ← tus ficheros SQL
    └── test/java/es/uib/prgava/tema4/ejercicios/ ← las pruebas
```

Los dos scripts, `biblioteca.sql` y `red.sql`, son **los mismos del tema**, y no hay que
modificarlos: las pruebas cuentan con sus datos tal cual. Si los cambias para probar algo,
devuélvelos a su estado original.

Además de las cuatro clases que tienes que escribir, hay tres ya escritas: los registros
`Medicion` y `Socio`, que usan los ejercicios de JDBC, y `ProbarSQL`.

## Cómo leer el esqueleto

En las **clases Java**, cada método que tienes que escribir trae ya su firma y su documentación,
y en el cuerpo un `// TODO 4.3.k` y un `throw new UnsupportedOperationException(...)`. **Borra ese
`throw`** al implementar el método.

En los **ficheros SQL**, el comentario del principio dice qué va dentro. Escribe debajo del
`-- TODO`; puedes dejar los comentarios, que no se ejecutan. Fíjate en lo que pide cada uno:

- Los de **4.1** y **4.2.1** son **scripts**: varias sentencias, `CREATE TABLE` e `INSERT`,
  separadas por punto y coma.
- Los de **4.2.2** y **4.2.3** son **una sola consulta** cada uno. La prueba compara sus filas,
  en orden, con las del enunciado; los nombres de las columnas no cuentan.
- Los de **4.2.4** se ejecutan **como en la consola**: si una sentencia falla, se sigue con la
  siguiente. Es lo que permite comprobar que la transacción deshace lo que se hizo antes del error.

Los diez ejercicios son independientes y se pueden resolver en cualquier orden, aunque siguen el
del tema y conviene respetarlo.

## Órdenes útiles

```bash
mvn test                                   # todas las pruebas
mvn -Dtest=ConsultasTest test              # solo una clase
mvn -q compile                             # solo compilar
```

## Integridad académica

El uso de asistentes de IA en estos ejercicios se rige por las **condiciones de uso de la IA** de la
[guía docente](https://uib-22354-programacion-avanzada.github.io/website/es/informaciones/guia-docente.html).
En resumen: puedes pedir explicaciones y revisión, pero entregar código que no sabes explicar,
justificar ni modificar se considera uso indebido. Estos ejercicios son la base de los Talleres y
del Examen, donde no hay asistente que valga.

## Licencia

El material de partida se publica bajo licencia [MIT](LICENSE) — copyright © 2026 Alejandro Mesejo.
**Las soluciones que escribas son tuyas.** Los enunciados y el resto del material docente están en
el [sitio web de la asignatura](https://uib-22354-programacion-avanzada.github.io/website/), bajo
licencia [CC BY-NC-SA 4.0](https://creativecommons.org/licenses/by-nc-sa/4.0/deed.en).
