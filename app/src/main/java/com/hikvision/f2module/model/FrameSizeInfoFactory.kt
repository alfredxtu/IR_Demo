package com.hikvision.f2module.model

import com.hikvision.f2module.Const
import com.hikvision.f2module.ModuleConfig

class FrameSizeInfoFactory {

    fun createFrameSizeInfo(config: ModuleConfig):FrameSizeInfo{
        return when(config.f2ModuleVideoCodingType){
            8->{
                FrameSizeInfoCodeType8(
                    config.modulePreviewSize.width,
                    config.modulePreviewSize.height,
                    config.f2ModuleVideoCodingTypeSize)
            }
            11->{
                FrameSizeInfoCodeType11(
                    config.modulePreviewSize.width,
                    config.modulePreviewSize.height,
                    config.f2ModuleVideoCodingTypeSize)
            }
            12->{
                FrameSizeInfoCodeType12(
                    config.modulePreviewSize.width,
                    config.modulePreviewSize.height,
                    config.f2ModuleVideoCodingTypeSize)
            }
            else->{
                FrameSizeInfoCodeType12(
                    config.modulePreviewSize.width,
                    config.modulePreviewSize.height,
                    config.f2ModuleVideoCodingTypeSize)
            }
        }
    }
}