package com.yourname.game3d

import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.PerspectiveCamera
import com.badlogic.gdx.graphics.VertexAttributes
import com.badlogic.gdx.graphics.g3d.*
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder
import com.badlogic.gdx.math.Vector3

class Game3D : ApplicationAdapter() {
    lateinit var modelBatch: ModelBatch
    lateinit var environment: Environment
    lateinit var cam: PerspectiveCamera
    
    lateinit var floorModel: Model
    lateinit var playerModel: Model
    lateinit var floorInstance: ModelInstance
    lateinit var playerInstance: ModelInstance

    var playerPos = Vector3(0f, 0.5f, 0f)

    override fun create() {
        modelBatch = ModelBatch()
        
        // Ánh sáng
        environment = Environment().apply {
            set(ColorAttribute(ColorAttribute.AmbientLight, 0.8f, 0.8f, 0.8f, 1f))
            add(DirectionalLight().set(1f, 1f, 1f, -0.8f, -0.5f, -0.2f))
        }

        // Camera 3D nhìn từ trên xuống
        cam = PerspectiveCamera(67f, Gdx.graphics.width.toFloat(), Gdx.graphics.height.toFloat())
        cam.position.set(0f, 15f, 15f)
        cam.lookAt(0f, 0f, 0f)
        cam.near = 1f
        cam.far = 100f
        cam.update()

        val modelBuilder = ModelBuilder()

        // 1. Tạo mặt phẳng 20x20 màu xanh lá
        floorModel = modelBuilder.createBox(
            20f, 0.1f, 20f,
            Material(ColorAttribute.createDiffuse(Color.GREEN)),
            (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong()
        )
        floorInstance = ModelInstance(floorModel)

        // 2. Tạo người chơi (Hình vuông màu đỏ - kích thước 1x1x1)
        playerModel = modelBuilder.createBox(
            1f, 1f, 1f,
            Material(ColorAttribute.createDiffuse(Color.RED)),
            (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong()
        )
        playerInstance = ModelInstance(playerModel)
    }

    override fun render() {
        Gdx.gl.glViewport(0, 0, Gdx.graphics.width, Gdx.graphics.height)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT or GL20.GL_DEPTH_BUFFER_BIT)
        Gdx.gl.glClearColor(0.5f, 0.7f, 1f, 1f) // Màu trời xanh

        // Cập nhật vị trí người chơi (sẽ nối Joystick sau)
        // Tạm thời cho tự di chuyển qua lại để test
	playerPos.x += (Math.sin(System.currentTimeMillis().toDouble() / 500.0) * 0.05).toFloat()
        playerPos.x = Math.max(-9.5f, Math.min(9.5f, playerPos.x))
        
        playerInstance.transform.setToTranslation(playerPos)

        cam.update()
        modelBatch.begin(cam)
        modelBatch.render(floorInstance, environment)
        modelBatch.render(playerInstance, environment)
        modelBatch.end()
    }

    override fun dispose() {
        modelBatch.dispose()
        floorModel.dispose()
        playerModel.dispose()
    }
}
