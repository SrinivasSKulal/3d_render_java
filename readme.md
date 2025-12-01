
# **Simple Java Software-Rendered 3D Engine**
![Source](http://blog.rogach.org/2015/08/how-to-create-your-own-simple-3d-render.html)
A minimal 3D renderer built from scratch in Java using pure software rasterization and Swing.
This project demonstrates the fundamentals of 3D transformations, triangle rasterization, barycentric filling, rotation matrices, and basic rendering pipelines.

---

## **Overview**

This project implements a simple software 3D renderer **without OpenGL or any GPU acceleration**.
Rendering is done manually using:

* 3×3 rotation matrices
* Vertex transformations
* Triangle rasterization
* Barycentric coordinate filling
* Java Swing for window/GUI

You can rotate the scene using:

* **Heading (Yaw)** slider
* **Pitch** slider

This allows real-time manipulation of 3D geometry rendered entirely on the CPU.

---






## **🖼 Preview**

*(Add your own screenshots here – suggested layout below)*

### **Static Example**


![Rendered Cube](assets/static.png)


### **Rotating**


![Rotation Demo](assets/render.gif)


---

## **🛠 Requirements**

* JDK 8 or newer
* Maven or IntelliJ / Eclipse / VS Code Java plugin
* Windows / Linux / macOS

---

## **▶ Running the Program**

### **Using IntelliJ / Eclipse**

Just open the project and run `Main.java`.

### **Using command line**

```bash
mvn exec:java "-Dexec.mainClass=org.example.Main"
```





