# Mi contrato para aprender ingeniería de software con IA

**Voy a usar IA para construir más rápido y reservarme el trabajo que me convierte en dueño técnico del sistema.** Soy capaz de seguir una ejecución real, predecir qué pasa al cambiar una condición, diagnosticar un fallo y defender una decisión con evidencia. Puedo consultar el repo y la documentación. Mi prueba de aprendizaje es resolver una variante sin que el agente me indique qué hacer.

## Qué respalda el método

| Evidencia | Cómo la aplico |
| --- | --- |
| Shen y Tamkin (2026) asignaron al azar a 52 desarrolladores a trabajar con o sin IA al aprender Trio, una librería de Python. El grupo con IA puntuó un 17 % menos en una evaluación inmediata, con la mayor diferencia en debugging. Algunos patrones de uso más activos se asociaron con mejores resultados dentro del grupo con IA. La muestra, la tarea corta y la medición inmediata limitan la generalización. Los patrones de uso son observacionales. | Puedo pedir código, pero también tengo que leerlo, anticipar su comportamiento y probar mi capacidad de depurarlo. [Preprint](https://arxiv.org/abs/2601.20245) · [Resumen del experimento](https://www.anthropic.com/research/AI-assistance-coding-skills) |
| Bastani et al. observaron en un experimento de matemáticas de secundaria que el acceso a una IA de uso libre mejoró el desempeño durante la práctica, pero lo perjudicó cuando se retiró la ayuda. Un tutor diseñado con restricciones mitigó gran parte de ese perjuicio. Es evidencia de otro dominio. | Le pido pistas graduadas cuando el razonamiento es lo que quiero practicar. Mido el desempeño sin IA por separado. [Estudio](https://dx.doi.org/10.2139/ssrn.4895486) |
| Sentance, Waite y Kallia (2019) evaluaron PRIMM en secundaria. Su secuencia empieza por predecir y ejecutar código existente, luego pasa a investigarlo, modificarlo y crear algo propio. | Uso código generado como material de estudio y termino con una modificación que hago yo. [Artículo](https://doi.org/10.1080/08993408.2019.1608781) |
| Roediger y Karpicke (2006) encontraron que recuperar información de memoria mejoró la retención demorada frente a volver a estudiar en su experimento con textos. | Retomo un flujo días después y lo reconstruyo de memoria antes de consultar mis notas. [Artículo](https://pubmed.ncbi.nlm.nih.gov/16507066/) |

Este contrato es una aplicación de esos resultados a proyectos de software. Las duraciones, la frecuencia y los criterios de cierre son decisiones prácticas que puedo ajustar según lo que logre hacer por mi cuenta.

## Las reglas que firmo

1. **Elijo un concepto y un comportamiento por cambio.** Antes de pedir código, escribo qué quiero que haga la feature, qué debe seguir siendo cierto bajo fallos y qué concepto quiero aprender. Si todo el stack es nuevo, empiezo con un recorrido pequeño que pueda ejecutar de punta a punta.
2. **Escribo mi hipótesis antes de leer la explicación.** Digo qué componente creo que tiene la responsabilidad, qué estado va a cambiar y qué espero observar. Si me falta información, pido dónde mirar o un ejemplo pequeño y hago la predicción después.
3. **Delego la escritura según lo que quiero practicar.** Puedo delegar scaffolding, fixtures, adaptadores repetitivos y sintaxis. En el mecanismo que estoy aprendiendo, hago personalmente una prueba, un diagnóstico o una modificación con efecto observable. También practico escribir una implementación mínima cuando leerla todavía me deja sin saber cómo intervenir.
4. **Reviso los cambios desde el comportamiento hasta el código.** Empiezo por el punto de entrada, las interfaces, los cambios de estado y las pruebas. Leo completas las funciones que aplican la regla principal o transforman los datos relevantes. Puedo dejar detalles mecánicos para cuando necesite tocarlos.
5. **Verifico las afirmaciones importantes.** Uso documentación oficial para saber qué garantiza la tecnología, código para saber qué configuré y un experimento para comprobar qué ocurre en mi proyecto. Si discrepan, anoto la versión y el contexto de ejecución antes de sacar conclusiones.
6. **Cierro con una prueba sin agente.** Puedo usar el editor, el depurador, los tests y la documentación. Primero explico y actúo por mi cuenta. Después uso IA para revisar mi razonamiento y detectar lo que se me escapó.

## Cómo trabajo una feature

| Paso | Lo que hago yo | Lo que le pido a la IA |
| --- | --- | --- |
| 1. Definir | Escribo un caso normal, un caso límite y la consecuencia observable. Elijo el concepto que quiero dominar. | Que me haga preguntas sobre ambigüedades y proponga un alcance pequeño. |
| 2. Orientarme | Localizo el punto de entrada y dibujo el recorrido hasta la respuesta. Marco quién lee o modifica datos y dónde puede fallar. | Que señale archivos y símbolos reales del repo. Le pido que fundamente cada salto del recorrido. |
| 3. Elegir | Comparo opciones contra mis restricciones y escribo qué evidencia cambiaría mi decisión. | Que critique mi propuesta y sugiera el experimento más barato para resolver la duda. |
| 4. Construir | Defino la prueba observable y reviso el diff en partes que pueda explicar. | Que implemente una parte acotada y entregue los comandos para reproducir el resultado. |
| 5. Investigar | Predigo, ejecuto y observo el flujo real. Cambio un parámetro, un input o el orden de eventos y vuelvo a predecir. | Que me sugiera dónde poner un breakpoint o qué dato registrar si mi predicción falla. |
| 6. Transferir | Hago una variante pequeña sin agente. Explico desde dónde empecé, qué cambié y qué prueba demuestra el resultado. | Una vez que termine, que revise mi cambio y me haga una pregunta sobre el caso que quedó abierto. |

En una sesión corta puedo hacer los pasos 1 a 3 con un solo flujo y dejar la implementación para la siguiente. Si el agente genera cinco cambios a la vez y pierdo el hilo, vuelvo al punto de entrada y reviso un cambio observable a la vez.

## Hasta dónde bajo para entender una tecnología

Primero sigo una ejecución concreta. En cada frontera pregunto **qué entra, qué sale, quién conserva el estado y qué garantía necesito**. Luego bajo una capa si una de esas respuestas depende de algo que todavía no puedo explicar.

| Pregunta | Evidencia que puedo buscar |
| --- | --- |
| ¿Quién llama a quién y en qué orden? | Una traza, un breakpoint o el stack de una ejecución. |
| ¿Cuándo se hace visible el cambio y a quién? | Una lectura desde otra conexión o un test con dos operaciones coordinadas. |
| ¿Qué pasa si falla a la mitad o se repite? | Un fallo inducido en local, el estado final y una prueba de reintento. |
| ¿Qué aporta este framework o librería aquí? | Un ejemplo mínimo que aísle el mecanismo, su documentación y la configuración que usa el repo. |
| ¿Cómo sé si hace falta bajar otra capa? | Mi predicción falla o la garantía que necesito sigue sin explicación. |

Por ejemplo, para estudiar concurrencia puedo empezar en el endpoint y llegar hasta la base de datos. Si lo que me interesa es si dos solicitudes pueden reservar el mismo slot, bajo hasta entender quién comprueba o impone esa regla, cuándo queda comprometida la escritura y cómo se manifiesta el conflicto. Puedo seguir una petición desde el navegador hasta la base de datos sin estudiar todos los internals del framework en la misma sesión.

## Cuando aparece un bug

1. **Reproduzco.** Anoto entrada, resultado esperado y resultado real. Reduzco el caso hasta poder repetirlo.
2. **Acoto.** Busco el primer punto observable donde la ejecución se desvía de mi predicción.
3. **Planteo una hipótesis.** Escribo qué dato debería observar si mi explicación es correcta y qué resultado la refutaría.
4. **Hago una prueba discriminante.** Cambio una sola condición o inspecciono el estado en una frontera. Si pido ayuda, pido una pista sobre qué medir y comparto el resultado antes de pedir otra.
5. **Corrijo y verifico.** Reproduzco el fallo con una prueba que falle antes de corregirlo y pase después, cuando sea viable. Explico el mecanismo que hacía posible el bug y compruebo que la solución cubra ese mecanismo.

## Ejemplo en PadelHub

**Objetivo de aprendizaje.** Entender cómo se protege una reserva cuando dos personas piden intervalos solapados en la misma cancha. Cada reserva guarda jugador, cancha, inicio, fin y estado; no hay una entidad de ocupación separada.

**Garantía.** No puede haber reservas confirmadas que se solapen en la misma cancha. La prueba coordina dos intentos, 18:00–19:30 y 19:00–20:00, con conexiones independientes y comprueba ambas respuestas y el estado final persistido. También comprueba que intervalos adyacentes y reservas en canchas distintas sí pueden coexistir.

**Decisión.** Una comprobación de disponibilidad en la app facilita dar feedback. Si dos solicitudes consultan antes de que alguna confirme su escritura, ambas podrían leer «disponible». Una restricción de exclusión sobre cancha e intervalo en la tabla de reservas, aplicada a las confirmadas, protege la regla final. Una clave única de hora de inicio no detectaría todos los solapamientos. La API traduce ese conflicto a HTTP 409.

**Cancelación y lista de espera.** Al confirmar la transacción de cancelación, el horario queda disponible para todos. Los suscritos reciben un aviso y usan el mismo flujo de reserva que cualquier otro jugador, sin prioridad ni plazo exclusivo. La cancelación y los avisos persistentes se guardan en una transacción; repetir la cancelación no duplica avisos. Puedo comprobar la regla haciendo competir a un suscrito y a otro jugador que no lo esté.

**Mi parte.** Antes de correr el caso, dibujo un orden de ejecución que permitiría la carrera. Observo las dos respuestas y el estado final. Luego hago un cambio pequeño sin agente, por ejemplo devolver una respuesta de conflicto que permita a la interfaz refrescar la disponibilidad. Compruebo que se mantenga la garantía y que un fallo de persistencia de otro tipo siga la ruta de error correspondiente.

## Qué anoto para defender una decisión

Una nota breve alcanza para una decisión que afecte al comportamiento, a la integridad de los datos o al costo de cambiar el sistema.

- **Problema y restricción.** Qué garantía necesito y en qué escenario importa.
- **Opciones.** Qué alternativas consideré y qué trade-off cambia mi elección.
- **Decisión y evidencia.** Qué elegí, por qué encaja con este proyecto y qué prueba, medición o documentación lo respalda.
- **Cuándo revisarla.** Qué cambio de requisitos o qué observación haría razonable reconsiderarla.

En entrevista puedo responder con esa misma secuencia en un minuto y luego mostrar el recorrido, el diff o la prueba si me preguntan cómo lo verifiqué.

## Prompt para pegar al abrir una sesión

> Estoy construyendo [feature] y quiero aprender [concepto]. El comportamiento esperado es [caso normal] y la garantía es [caso límite o fallo].
>
> Empezá por ubicar el flujo en el repo, con archivos y símbolos concretos. Decime qué dato pasa por cada frontera y qué parte todavía hay que comprobar. Pedime mi predicción sobre el comportamiento antes de confirmarla. Si estoy trabado, dame primero una pista y una forma de verificarla. Si te pido implementación, trabajá una parte pequeña y mostrame cómo comprobarla.
>
> Al revisar una decisión, cuestioná mis supuestos y mencioná la alternativa más relevante según mis restricciones. Para cerrar, planteame una variante concreta que pueda implementar o diagnosticar por mi cuenta. Esperá a que entregue mi intento antes de mostrar la resolución.

## Cómo sé que aprendí

Al terminar la feature, me hago estas preguntas sin ayuda del agente y verifico mis respuestas contra el sistema.

- [ ] **Explicar.** ¿Puedo dibujar el recorrido completo desde una entrada hasta el resultado y señalar quién controla el estado?
- [ ] **Predecir.** ¿Puedo anticipar la respuesta y el estado final en un caso que todavía no ejecuté?
- [ ] **Depurar.** Ante un fallo nuevo, ¿puedo encontrar la primera desviación y comprobar una causa?
- [ ] **Cambiar.** ¿Puedo localizar dónde va una nueva regla, modificarla y demostrar el efecto con una prueba?
- [ ] **Defender.** ¿Puedo justificar la decisión, describir su costo y decir qué dato o requisito me haría revisarla?

Uno o dos días después, reconstruyo el flujo antes de abrir el chat o mis notas y compruebo dónde me equivoqué. La semana siguiente pruebo una variante nueva que use el mismo concepto. Si dependo de la ayuda del agente, elijo el punto exacto donde me trabé y lo convierto en el objetivo de la siguiente sesión.
