import { useNavigate, useLocation } from 'react-router-dom'  
import type { MenuProps } from 'antd';
import { Image } from 'antd'
import './Menu.scss'
import { Menu as AntdMenu } from 'antd';
import start from '/Start.png'
import settings from '/Settings.png'

const AppMenu: React.FC = () => {
    const navigate = useNavigate();
    const location = useLocation();  // 新增 location 获取

    // 点击事件处理
    const onClick: MenuProps['onClick'] = (e) => {
        navigate(e.key);
    };

    return (
        <div className='menu'>
            <AntdMenu 
                theme="dark" 
                mode="vertical"
                selectedKeys={[location.pathname]}  // 动态选中状态
                onClick={onClick}  // 事件绑定到整个菜单
            >
                <AntdMenu.Item className='menu-item' key="/game"><Image preview={false} src={start}/></AntdMenu.Item>
                <AntdMenu.Item className='menu-item' key="/settings"><Image preview={false} src={settings}/></AntdMenu.Item>
            </AntdMenu>
        </div>
    )
}

export default AppMenu;